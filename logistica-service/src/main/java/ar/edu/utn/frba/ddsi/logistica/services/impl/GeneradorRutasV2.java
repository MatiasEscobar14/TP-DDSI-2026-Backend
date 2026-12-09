package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.client.IDonacionesClient;
import ar.edu.utn.frba.ddsi.logistica.client.PlanificadorExternoClient;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.DonacionPlanificacionDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.*;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.*;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import java.time.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class GeneradorRutasV2 {
    private final IDonacionesClient donacionesClient;
    private final PlanificadorExternoClient planificadorClient;
    private final PreparadorEntregaPlanificacion preparador;
    private final ICamionRepository camionRepository;
    private final IEntregaRepository entregaRepository;
    private final IPlanificacionRutasRepository planificacionRepository;
    private final IDepositoRepository depositoRepository;

    @Value("${logistica.planificacion.zona:America/Argentina/Buenos_Aires}")
    private String zona;
    @Value("${logistica.planificacion.inicio:08:00}")
    private String horaInicio;
    @Value("${logistica.planificacion.fin:18:00}")
    private String horaFin;

    public void planificar() { planificar(null); }

    public void planificar(String ejecucionId) { planificar(ejecucionId, List.of(), List.of()); }

    public synchronized void planificar(String ejecucionId, List<Long> donacionIds, List<String> camionIds) {
        Deposito deposito = obtenerDeposito();
        WarehouseDTO warehouse = mapearAWarehouseDTO(deposito);
        LocalDate jornada = LocalDate.now(ZoneId.of(zona)).plusDays(1);
        TimeWindowDTO horario = obtenerHorario(jornada);
        planificadorClient.validarConfiguracion();
        List<DonacionPlanificacionDTO> donaciones = donacionesClient.obtenerDonacionesAsignadas();
        if (!donacionIds.isEmpty()) {
            donaciones = donaciones.stream().filter(d -> donacionIds.contains(d.id())).toList();
            if (!donaciones.stream().map(DonacionPlanificacionDTO::id).collect(java.util.stream.Collectors.toSet()).containsAll(donacionIds))
                throw new IllegalArgumentException("Hay donaciones seleccionadas no elegibles o sin medidas/contactos/destino completos");
        }
        List<DeliveryDTO> entregas = prepararEntregas(donaciones);

        for (int desde = 0; desde < entregas.size(); desde += 100) {
            List<Camion> camiones = obtenerCamionesDisponibles(camionIds);
            if (camiones.isEmpty()) {
                log.info("No hay más camiones disponibles. Las entregas restantes quedan pendientes.");
                return;
            }
            int hasta = Math.min(desde + 100, entregas.size());
            List<DeliveryDTO> lote = entregas.subList(desde, hasta);
            enviarSolicitud(lote, camiones, jornada, horario, warehouse, ejecucionId);
        }
    }

    private List<DeliveryDTO> prepararEntregas(List<DonacionPlanificacionDTO> donaciones) {
        List<DeliveryDTO> resultado = new ArrayList<>();
        var ids = new java.util.HashSet<Long>();
        for (DonacionPlanificacionDTO donacion : donaciones) {
            if (donacion == null || donacion.id() == null) {
                log.warn("Se recibió una donación sin identificador.");
                continue;
            }
            if (!ids.add(donacion.id())) continue;
            Entrega entrega = entregaRepository.findByIdDonacion(donacion.id()).orElse(null);
            if (entrega != null && (entrega.getEstado() != EstadoEntrega.PENDIENTE
                    || entrega.getRutaId() != null || entrega.getPlanificacionId() != null)) {
                continue;
            }
            if (entrega == null) {
                entrega = new Entrega();
                entrega.setId("DON-" + donacion.id());
                entrega.setIdDonacion(donacion.id());
            }
            try {
                DeliveryDTO delivery = preparador.mapearADeliveryDTO(donacion, entrega.getId());
                entrega.setDonacion(preparador.mapearADonacion(donacion));
                entregaRepository.save(entrega);
                resultado.add(delivery);
            } catch (IllegalArgumentException e) {
                // TODO Donaciones: completar dirección, volumen y peso de los bienes en UNIDAD.
                log.warn("No se planifica la donación {}: {}", donacion.id(), e.getMessage());
            }
        }
        return resultado;
    }

    private List<Camion> obtenerCamionesDisponibles(List<String> camionIds) {
        return camionRepository.findAll().stream()
                .filter(c -> camionIds.isEmpty() || camionIds.contains(c.getId()))
                .filter(Camion::isDisponibleParaPlanificacion)
                .limit(10)
                .toList();
    }

    private void enviarSolicitud(List<DeliveryDTO> lote, List<Camion> camiones,
                                 LocalDate jornada, TimeWindowDTO horario, WarehouseDTO deposito, String ejecucionId) {
        String requestId = UUID.randomUUID().toString();
        List<TruckDTO> trucks = camiones.stream().map(camion -> new TruckDTO(
                camion.getId(), camion.getCapacidadCarga().doubleValue(),
                camion.getCapacidadVolumen().doubleValue())).toList();
        PlanRouteDTO solicitud = new PlanRouteDTO(requestId, horario, deposito, List.copyOf(lote), trucks);

        PlanificacionRutas planificacion = new PlanificacionRutas();
        planificacion.setId(requestId);
        planificacion.setEjecucionId(ejecucionId);
        planificacion.setSolicitud(solicitud);
        planificacionRepository.save(planificacion);

        // Guardamos qué entregas y camiones están esperando el resultado de esta solicitud.
        for (Camion camion : camiones) {
            camion.reservar(requestId, jornada);
            camionRepository.save(camion);
        }
        for (DeliveryDTO delivery : lote) {
            Entrega entrega = entregaRepository.findById(delivery.deliveryCode()).orElseThrow();
            entrega.setPlanificacionId(requestId);
            entregaRepository.save(entrega);
        }

        try {
            PlanRouteResponseDTO respuesta = planificadorClient.solicitar(solicitud);
            if (!requestId.equals(respuesta.requestId())) {
                throw new IllegalStateException("El proveedor respondió con otro requestId");
            }
            // El callback puede haber llegado antes que la respuesta del POST.
            PlanificacionRutas actual = planificacionRepository.findById(requestId).orElseThrow();
            if ("PREPARADA".equals(actual.getEstado())) {
                actual.setEstado("ENVIADA");
                planificacionRepository.save(actual);
            }
            log.info("Planificación enviada: {}", requestId);
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode().value() == 409 || e.getStatusCode().value() == 429) {
                planificacion.setEstado("ENVIO_INCIERTO");
                planificacion.setUltimoError("Consultar resultado del proveedor antes de liberar recursos");
                planificacionRepository.save(planificacion);
                throw e;
            }
            planificacion.setEstado("FALLIDA");
            planificacion.setUltimoError("Proveedor HTTP " + e.getStatusCode().value());
            planificacionRepository.save(planificacion);
            liberarRecursos(planificacion);
            throw e;
        } catch (RuntimeException e) {
            // Si hubo timeout, el proveedor podría haber recibido el trabajo: no duplicarlo.
            PlanificacionRutas actual = planificacionRepository.findById(requestId).orElseThrow();
            if ("PREPARADA".equals(actual.getEstado()) || "ENVIADA".equals(actual.getEstado())) {
                actual.setEstado("ENVIO_INCIERTO");
                actual.setUltimoError("Consultar el resultado antes de volver a enviar");
                planificacionRepository.save(actual);
            }
            throw e;
        }
    }

    private void liberarRecursos(PlanificacionRutas planificacion) {
        for (TruckDTO truck : planificacion.getSolicitud().trucks()) {
            Camion camion = camionRepository.findById(truck.truckId()).orElseThrow();
            camion.liberarReserva(planificacion.getId());
            camionRepository.save(camion);
        }
        for (DeliveryDTO delivery : planificacion.getSolicitud().deliveries()) {
            Entrega entrega = entregaRepository.findById(delivery.deliveryCode()).orElseThrow();
            entrega.setPlanificacionId(null);
            entregaRepository.save(entrega);
        }
    }

    private TimeWindowDTO obtenerHorario(LocalDate jornada) {
        ZoneId zone = ZoneId.of(zona);
        ZonedDateTime inicio = jornada.atTime(LocalTime.parse(horaInicio)).atZone(zone);
        ZonedDateTime fin = jornada.atTime(LocalTime.parse(horaFin)).atZone(zone);
        if (!fin.isAfter(inicio)) throw new IllegalArgumentException("Horario de reparto inválido");
        return new TimeWindowDTO(inicio.toInstant().toString(), fin.toInstant().toString());
    }

    private Deposito obtenerDeposito() {
        List<Deposito> depositos = depositoRepository.findAll();
        if (depositos.isEmpty()) {
            throw new IllegalStateException("No hay un depósito registrado");
        }
        if (depositos.size() > 1) {
            throw new IllegalStateException("El sistema debe tener un único depósito");
        }
        return depositos.getFirst();
    }

    private WarehouseDTO mapearAWarehouseDTO(Deposito deposito) {
        var ubicacion = deposito.getUbicacion();
        if (ubicacion == null || ubicacion.getDireccion() == null || ubicacion.getDireccion().isBlank()
                || ubicacion.getLatitud() == null || ubicacion.getLongitud() == null) {
            throw new IllegalStateException("El depósito debe tener dirección, latitud y longitud");
        }
        double latitud = Double.parseDouble(ubicacion.getLatitud());
        double longitud = Double.parseDouble(ubicacion.getLongitud());
        if (!Double.isFinite(latitud) || !Double.isFinite(longitud)
                || Math.abs(latitud) > 90 || Math.abs(longitud) > 180) {
            throw new IllegalArgumentException("Coordenadas del depósito inválidas");
        }
        return new WarehouseDTO(latitud, longitud, ubicacion.getDireccion());
    }
}
