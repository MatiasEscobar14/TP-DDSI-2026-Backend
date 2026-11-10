package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.client.PlanificadorExternoClient;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.*;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.*;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.*;
import ar.edu.utn.frba.ddsi.logistica.models.enums.*;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.*;
import ar.edu.utn.frba.ddsi.logistica.services.impl.ResultadoPlanificacionService;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class ResultadoPlanificacionServiceTest {
    @Test void asociaEnOrdenLiberaNoAsignadasYNoDuplicaCallback() {
        var planes = mock(IPlanificacionRutasRepository.class);
        var camiones = mock(ICamionRepository.class);
        var entregas = mock(IEntregaRepository.class);
        var rutas = mock(IRutaRepository.class);
        var eventos = mock(org.springframework.context.ApplicationEventPublisher.class);
        var servicio = new ResultadoPlanificacionService(planes, camiones, entregas, rutas, mock(PlanificadorExternoClient.class), eventos);
        Camion camion = new Camion(); camion.setId("c1"); camion.reservar("solicitud", LocalDate.now());
        Camion libre = new Camion(); libre.setId("c2"); libre.reservar("solicitud", LocalDate.now());
        Map<String, Entrega> mapa = new HashMap<>();
        for (String id : List.of("e1", "e2", "e3")) {
            Entrega e = new Entrega(); e.setId(id); e.setPlanificacionId("solicitud");
            var donacion = new ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion();
            donacion.setIdDonacion(Long.valueOf(id.substring(1)));
            donacion.setEstado(EstadoDonacion.ASIGNACION_REALIZADA);
            e.setDonacion(donacion);
            mapa.put(id, e);
        }
        PlanificacionRutas plan = new PlanificacionRutas(); plan.setId("solicitud"); plan.setEstado("ENVIADA");
        plan.setSolicitud(new PlanRouteDTO("solicitud", null, null,
                mapa.keySet().stream().map(id -> new DeliveryDTO(id, 0.0, 0.0, "Calle", 1.0, 1.0)).toList(),
                List.of(new TruckDTO("c1", 100.0, 10.0), new TruckDTO("c2", 100.0, 10.0))));
        when(planes.findById("solicitud")).thenReturn(Optional.of(plan));
        when(camiones.findById("c1")).thenReturn(Optional.of(camion));
        when(camiones.findById("c2")).thenReturn(Optional.of(libre));
        when(entregas.findById(anyString())).thenAnswer(inv -> Optional.of(mapa.get(inv.getArgument(0))));
        when(rutas.findById(anyString())).thenReturn(Optional.empty());
        var resultado = new PlanningResultDto(List.of(new RouteResultDto("c1", "ruta", null, null, 10.0, 30,
                List.of(new StopDto(2, "e2", null), new StopDto(1, "e1", null)))),
                List.of(new UnassignedDeliveryDto("e3", "Sin capacidad")));
        var evento = new RespuestaRutaDTO("evento", "routing.completed", "solicitud", null, resultado, null);
        assertTrue(servicio.procesar(evento));
        assertEquals("COMPLETADA", plan.getEstado());
        assertEquals(EstadoCamion.ASIGNADO, camion.getEstado());
        assertTrue(libre.isDisponible());
        assertEquals(EstadoEntrega.ASIGNADA, mapa.get("e1").getEstado());
        assertEquals(EstadoEntrega.PENDIENTE, mapa.get("e3").getEstado());
        assertEquals(EstadoDonacion.LISTA_PARA_ENTREGAR, mapa.get("e1").getDonacion().getEstado());
        assertEquals(EstadoDonacion.LISTA_PARA_ENTREGAR, mapa.get("e2").getDonacion().getEstado());
        assertEquals(EstadoDonacion.ASIGNACION_REALIZADA, mapa.get("e3").getDonacion().getEstado());
        assertNull(mapa.get("e3").getPlanificacionId());
        var guardada = org.mockito.ArgumentCaptor.forClass(Ruta.class);
        verify(rutas).save(guardada.capture());
        assertEquals(List.of("e1", "e2"), guardada.getValue().getEntregaIds());
        assertTrue(servicio.procesar(evento));
        verify(rutas, times(1)).save(any());
        var publicados = org.mockito.ArgumentCaptor.forClass(ar.edu.utn.frba.ddsi.logistica.events.dto.CambioEstadoDonacionEvent.class);
        verify(eventos, times(2)).publishEvent(publicados.capture());
        assertEquals(Set.of(1L, 2L), publicados.getAllValues().stream()
                .map(ar.edu.utn.frba.ddsi.logistica.events.dto.CambioEstadoDonacionEvent::donacionId)
                .collect(java.util.stream.Collectors.toSet()));
        assertTrue(publicados.getAllValues().stream().allMatch(e -> e.estadoDonacion().equals("LISTA_PARA_ENTREGAR")
                && e.registroDonacionId() == null && e.eventId() != null));
    }

    @Test void falloDePlanificacionNoPublicaUnCambioDeEstadoDeDonacion() {
        var planes = mock(IPlanificacionRutasRepository.class);
        var eventos = mock(org.springframework.context.ApplicationEventPublisher.class);
        var servicio = new ResultadoPlanificacionService(planes, mock(ICamionRepository.class),
                mock(IEntregaRepository.class), mock(IRutaRepository.class), mock(PlanificadorExternoClient.class), eventos);
        PlanificacionRutas plan = new PlanificacionRutas();
        plan.setId("solicitud");
        plan.setSolicitud(new PlanRouteDTO("solicitud", null, null, List.of(), List.of()));
        when(planes.findById("solicitud")).thenReturn(Optional.of(plan));
        var evento = new RespuestaRutaDTO("evento", "routing.failed", "solicitud", null, null,
                new RoutingErrorDto("SIN_RUTA", "No se pudo planificar"));
        assertTrue(servicio.procesar(evento));
        assertEquals("FALLIDA", plan.getEstado());
        verifyNoInteractions(eventos);
    }
}
