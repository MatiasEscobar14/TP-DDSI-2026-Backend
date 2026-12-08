package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.client.PlanificadorExternoClient;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.*;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.*;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.*;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoCamion;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.context.ApplicationEventPublisher;
import ar.edu.utn.frba.ddsi.logistica.events.dto.CambioEstadoDonacionEvent;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ResultadoPlanificacionService {
    private final IPlanificacionRutasRepository planificacionRepository;
    private final ICamionRepository camionRepository;
    private final IEntregaRepository entregaRepository;
    private final IRutaRepository rutaRepository;
    private final PlanificadorExternoClient planificadorClient;
    private final ApplicationEventPublisher eventPublisher;

    public synchronized boolean procesar(RespuestaRutaDTO evento) {
        PlanificacionRutas planificacion = planificacionRepository.findById(evento.request_id()).orElse(null);
        if (planificacion == null) return false;
        if ("COMPLETADA".equals(planificacion.getEstado()) || "FALLIDA".equals(planificacion.getEstado())) {
            return true; // El proveedor puede notificar el mismo resultado más de una vez.
        }

        if ("routing.completed".equals(evento.event_type())) {
            validarResultado(planificacion, evento.data());
            for (RouteResultDto ruta : evento.data().routes()) {
                guardarRuta(planificacion, ruta);
            }
            planificacion.setEstado("COMPLETADA");
        } else if ("routing.failed".equals(evento.event_type())) {
            planificacion.setEstado("FALLIDA");
            planificacion.setUltimoError(evento.error() == null ? "Error del proveedor" : evento.error().message());
        } else {
            throw new IllegalArgumentException("Tipo de evento desconocido");
        }

        liberarRecursosNoAsignados(planificacion);
        planificacionRepository.save(planificacion);
        return true;
    }

    private void guardarRuta(PlanificacionRutas planificacion, RouteResultDto resultado) {
        // Un identificador estable evita crear otra ruta si se repite el callback.
        String rutaId = planificacion.getId() + ":" + resultado.assignedRouteId();
        Camion camion = camionRepository.findById(resultado.truckId()).orElseThrow();
        if (camion.getEstado() == EstadoCamion.RESERVADO) {
            camion.confirmarAsignacion(planificacion.getId(), rutaId);
            camionRepository.save(camion);
        }
        if (!rutaId.equals(camion.getRutaAsignadaId())) {
            throw new IllegalStateException("El camión está asignado a otra ruta");
        }

        List<StopDto> paradas = resultado.stops().stream()
                .sorted(Comparator.comparing(StopDto::stopNumber)).toList();
        List<Entrega> entregas = new ArrayList<>();
        List<Entrega> entregasAsignadas = new ArrayList<>();
        for (StopDto parada : paradas) {
            Entrega entrega = entregaRepository.findById(parada.deliveryCode()).orElseThrow();
            if (entrega.getRutaId() == null) {
                entrega.asignarARuta(rutaId, camion, parada.stopNumber(), "Planificador automático");
                entregaRepository.save(entrega);
                entregasAsignadas.add(entrega);
            } else if (!rutaId.equals(entrega.getRutaId())) {
                throw new IllegalStateException("La entrega pertenece a otra ruta");
            }
            entregas.add(entrega);
        }

        Ruta ruta = rutaRepository.findById(rutaId).orElseGet(() -> new Ruta(camion));
        ruta.setId(rutaId);
        ruta.setPlanificacionId(planificacion.getId());
        ruta.setEntregas(entregas);
        ruta.setEntregaIds(entregas.stream().map(Entrega::getId).toList());
        rutaRepository.save(ruta);

        // Los eventos se recuperan desde la ruta persistida, incluso si RabbitMQ está caído.
    }

    private void liberarRecursosNoAsignados(PlanificacionRutas planificacion) {
        for (TruckDTO truck : planificacion.getSolicitud().trucks()) {
            Camion camion = camionRepository.findById(truck.truckId()).orElseThrow();
            if (camion.getEstado() == EstadoCamion.RESERVADO
                    && planificacion.getId().equals(camion.getPlanificacionId())) {
                camion.liberarReserva(planificacion.getId());
                camionRepository.save(camion);
            }
        }
        for (DeliveryDTO delivery : planificacion.getSolicitud().deliveries()) {
            Entrega entrega = entregaRepository.findById(delivery.deliveryCode()).orElseThrow();
            if (entrega.getRutaId() == null && planificacion.getId().equals(entrega.getPlanificacionId())) {
                entrega.setPlanificacionId(null);
                entregaRepository.save(entrega);
            }
        }
        // Las no asignadas siguen PENDIENTE y el próximo cron vuelve a considerarlas.
    }

    private void validarResultado(PlanificacionRutas planificacion, PlanningResultDto resultado) {
        if (resultado == null || resultado.routes() == null || resultado.unassignedDeliveries() == null) {
            throw new IllegalArgumentException("Resultado incompleto");
        }
        Set<String> entregasEsperadas = new HashSet<>(planificacion.getSolicitud().deliveries().stream()
                .map(DeliveryDTO::deliveryCode).toList());
        Set<String> camionesEsperados = new HashSet<>(planificacion.getSolicitud().trucks().stream()
                .map(TruckDTO::truckId).toList());
        Set<String> entregasRecibidas = new HashSet<>();
        Set<String> rutasRecibidas = new HashSet<>();
        for (RouteResultDto ruta : resultado.routes()) {
            if (ruta == null || ruta.assignedRouteId() == null || ruta.assignedRouteId().isBlank() || !rutasRecibidas.add(ruta.assignedRouteId()) || !camionesEsperados.remove(ruta.truckId())
                    || ruta.stops() == null || ruta.stops().isEmpty()) {
                throw new IllegalArgumentException("Ruta o camión inválido");
            }
            Camion reservado = camionRepository.findById(ruta.truckId()).orElseThrow();
            String idRuta = planificacion.getId() + ":" + ruta.assignedRouteId();
            if (!(reservado.getEstado() == EstadoCamion.RESERVADO && planificacion.getId().equals(reservado.getPlanificacionId()))
                    && !idRuta.equals(reservado.getRutaAsignadaId()))
                throw new IllegalStateException("El camión ya no está reservado para esta solicitud");
            var capacidad = planificacion.getSolicitud().trucks().stream().filter(t -> t.truckId().equals(ruta.truckId())).findFirst().orElseThrow();
            double peso = 0, volumen = 0;
            Set<Integer> ordenes = new HashSet<>();
            for (StopDto parada : ruta.stops()) {
                if (parada == null || parada.stopNumber() == null || parada.stopNumber() < 1 || !ordenes.add(parada.stopNumber())
                        || !entregasEsperadas.contains(parada.deliveryCode()) || !entregasRecibidas.add(parada.deliveryCode())) {
                    throw new IllegalArgumentException("Parada inválida o duplicada");
                }
                var carga = planificacion.getSolicitud().deliveries().stream().filter(d -> d.deliveryCode().equals(parada.deliveryCode())).findFirst().orElseThrow();
                peso += carga.WeightKg(); volumen += carga.VolumeM3();
                Entrega entrega = entregaRepository.findById(parada.deliveryCode()).orElseThrow();
                if (!planificacion.getId().equals(entrega.getPlanificacionId())) {
                    throw new IllegalStateException("Entrega ajena a la planificación");
                }
                String rutaId = planificacion.getId() + ":" + ruta.assignedRouteId();
                if (entrega.getRutaId() == null) {
                    Camion camion = camionRepository.findById(ruta.truckId()).orElseThrow();
                    entrega.validarAsignacionARuta(rutaId, camion, parada.stopNumber());
                } else if (!rutaId.equals(entrega.getRutaId())) {
                    throw new IllegalStateException("La entrega pertenece a otra ruta");
                }
            }
            if (peso > capacidad.weightCapacityKg() || volumen > capacidad.volumeCapacityM3())
                throw new IllegalArgumentException("El resultado excede la capacidad física del camión");
        }
        for (UnassignedDeliveryDto entrega : resultado.unassignedDeliveries()) {
            if (entrega == null || !entregasEsperadas.contains(entrega.deliveryCode()) || !entregasRecibidas.add(entrega.deliveryCode())) {
                throw new IllegalArgumentException("Entrega no asignada inválida o duplicada");
            }
        }
        if (!entregasRecibidas.equals(entregasEsperadas)) {
            throw new IllegalArgumentException("Faltan entregas en la respuesta del proveedor");
        }
    }

    /** Consulta manual si se perdió el callback o no se conoce el resultado del envío. */
    public PlanRouteResponseDTO consultarResultado(String requestId) {
        if (!planificacionRepository.existsById(requestId)) {
            throw new IllegalArgumentException("No existe la planificación " + requestId);
        }
        PlanRouteResponseDTO respuesta = planificadorClient.consultar(requestId);
        if (!requestId.equals(respuesta.requestId())) throw new IllegalStateException("requestId inesperado");
        if ("COMPLETED".equals(respuesta.status()) || "FAILED".equals(respuesta.status())) {
            String tipo = "COMPLETED".equals(respuesta.status()) ? "routing.completed" : "routing.failed";
            procesar(new RespuestaRutaDTO(null, tipo, requestId, null, respuesta.result(), respuesta.error()));
        }
        return respuesta;
    }
}
