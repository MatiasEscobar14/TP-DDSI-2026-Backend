package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dtos.output.*;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Ubicacion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.ICamionRepository;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IEntregaRepository;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import ar.edu.utn.frba.ddsi.logistica.services.interfaces.IGeneradorRutasAutomaticoService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GeneradorRutasAutomaticoService implements IGeneradorRutasAutomaticoService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ICamionRepository camionRepository;
    private final IEntregaRepository entregaRepository;

    @Value("${app.webhook.apiExterna}")
    private String apiBaseUrl;

    @Value("${app.webhook.api-key}")
    private String apiKey;

    @Scheduled(cron = "0 0 2 * * *") // A las 2:00 AM (horario de baja carga)
    public void planificarRutasProximaJornada() {
        System.out.println("Cron activado (02:00 AM) - Generando planes de rutas para la próxima jornada...");

        try {
            String requestId = UUID.randomUUID().toString();
            PlanRouteDTO requestDTO = construirDtoDeRuta(requestId);

            if (requestDTO.deliveries().isEmpty()) {
                System.out.println("No hay entregas pendientes para planificar.");
                return;
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(apiKey);
            headers.set("Content-Type", "application/json");

            restTemplate.exchange(apiBaseUrl, HttpMethod.POST, new HttpEntity<>(requestDTO, headers), Object.class);
            System.out.println("Solicitud de ruta enviada automáticamente con ID: " + requestId);

        } catch (Exception e) {
            System.err.println("Error en la planificación automática: " + e.getMessage());
        }
    }

    private PlanRouteDTO construirDtoDeRuta(String requestId) {
        List<Camion> camionesEnMemoria = camionRepository.findAll();

        List<TruckDTO> trucks = camionesEnMemoria.stream()
                .map(this::mapearATruckDTO)
                .toList();

        List<DeliveryDTO> deliveries = buscarEntregasPendientes()
                .stream()
                .filter(this::validarEntregaConCapacidadCamion) // <-- FILTRO DE CAPACIDAD DE CARGA
                .map(this::mapearADeliveryDTO)
                .toList();

        String fechaManana = LocalDate.now().plusDays(1).toString();
        TimeWindowDTO timeWindow = new TimeWindowDTO(fechaManana + "T08:00:00Z", fechaManana + "T18:00:00Z");

        WarehouseDTO warehouse = new WarehouseDTO(-34.603722, -58.381592, "Depósito Central UTN");

        return new PlanRouteDTO(requestId, timeWindow, warehouse, deliveries, trucks);
    }

    private List<Entrega> buscarEntregasPendientes() {
        return entregaRepository.findAll()
                .stream()
                .filter(e -> e.getEstado() == EstadoEntrega.PENDIENTE)
                .toList();
    }

    private TruckDTO mapearATruckDTO(Camion c) {
        double capacidadCarga = 0.0;
        if (c.getCapacidadCarga() != null) {
            capacidadCarga = c.getCapacidadCarga().doubleValue();
        }

        double capacidadVolumen = 0.0;
        if (c.getCapacidadVolumen() != null) {
            capacidadVolumen = c.getCapacidadVolumen().doubleValue();
        }

        return new TruckDTO(c.getPatente(), capacidadCarga, capacidadVolumen);
    }

    private DeliveryDTO mapearADeliveryDTO(Entrega e) {
        Donacion donacion = e.getDonacion();
        Ubicacion ubicacion = null;

        if (donacion != null) {
            if (donacion.getEntidadDestino() != null) {
                ubicacion = donacion.getEntidadDestino().getUbicacion();
            }
        }

        double lat = 0.0;
        if (ubicacion != null) {
            if (ubicacion.getLatitud() != null) {
                lat = Double.parseDouble(ubicacion.getLatitud());
            }
        }

        double lon = 0.0;
        if (ubicacion != null) {
            if (ubicacion.getLongitud() != null) {
                lon = Double.parseDouble(ubicacion.getLongitud());
            }
        }

        String direccion = "Sin dirección";
        if (ubicacion != null) {
            if (ubicacion.getDireccion() != null) {
                direccion = ubicacion.getDireccion();
            }
        }

        return new DeliveryDTO(
                "DEL-" + e.getIdEntrega(),
                lat,
                lon,
                direccion,
                0.0,
                0.0
        );
    }

    private boolean validarEntregaConCapacidadCamion(Entrega entrega) {
        if (entrega == null) {
            return false;
        }
        Donacion donacion = entrega.getDonacion();
        if (donacion == null) {
            return false;
        }

        double pesoDonacion = donacion.calcularPesoTotalKg();
        List<Camion> camiones = camionRepository.findAll();

        for (Camion camion : camiones) {
            if (camion.getCapacidadCarga() != null) {
                if (pesoDonacion <= camion.getCapacidadCarga().doubleValue()) {
                    return true;
                }
            }
        }

        return false;
    }
}