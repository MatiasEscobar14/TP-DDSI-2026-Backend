package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.*;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoCamion;
import ar.edu.utn.frba.ddsi.logistica.mappers.ICamionMapperImpl;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.*;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.*;
import ar.edu.utn.frba.ddsi.logistica.services.impl.*;
import ar.edu.utn.frba.ddsi.logistica.controllers.CamionController;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ContratosAdministracionLogisticaTest {
    @Test void camionExponeConductorYEstadoDelDominioSinPerderChofer() {
        assertFalse(new Camion().isDisponibleParaPlanificacion());
        var c = new Camion(); c.setId("c1"); c.modificar("COD1", "ABC123", 500.0, 10.0, 3.0);
        c.asignarConductor("chofer1");
        var mapper = new ICamionMapperImpl();
        var dto = mapper.toDTO(c);
        assertEquals("COD1", dto.codigo()); assertEquals("chofer1", dto.chofer());
        assertEquals(dto.chofer(), dto.conductor()); assertTrue(dto.disponibleParaPlanificacion());
        assertEquals("chofer1", mapper.toEntity(dto).getConductor());
        c.reservar("p1", java.time.LocalDate.now());
        assertFalse(mapper.toDTO(c).disponibleParaPlanificacion());
        assertEquals(EstadoCamion.RESERVADO, mapper.toDTO(c).estado());
        assertThrows(IllegalStateException.class, () -> c.modificar("COD1", "ABC123", 600.0, 10.0, 3.0));
        assertThrows(IllegalStateException.class, c::validarSinTrabajoAsignado);
    }

    @Test void consultaDistingueEnvioDeFinalizacionYPendientesDeCadaSolicitud() {
        var ejecuciones = mock(IEjecucionPlanificacionRepository.class);
        var planes = mock(IPlanificacionRutasRepository.class);
        var rutas = mock(IRutaRepository.class); var entregas = mock(IEntregaRepository.class);
        var service = new ConsultaPlanificacionService(ejecuciones, planes, rutas, entregas);
        var e = new EjecucionPlanificacion(); e.setId("e1"); e.setEstado("SOLICITADA"); e.setDonacionIds(List.of(1L, 2L, 3L));
        var p = new PlanificacionRutas(); p.setId("p1"); p.setEjecucionId("e1"); p.setEstado("ENVIADA");
        p.setSolicitud(new PlanRouteDTO("p1", null, null, List.of(
                new DeliveryDTO("d1", null, null, null, 1.0, 1.0), new DeliveryDTO("d2", null, null, null, 1.0, 1.0)), List.of()));
        when(ejecuciones.findById("e1")).thenReturn(Optional.of(e)); when(planes.findByEjecucionId("e1")).thenReturn(List.of(p));
        when(planes.findById("p1")).thenReturn(Optional.of(p));
        var d1 = new Entrega(); d1.setIdDonacion(1L); var d2 = new Entrega(); d2.setIdDonacion(2L);
        when(entregas.findById("d1")).thenReturn(Optional.of(d1)); when(entregas.findById("d2")).thenReturn(Optional.of(d2));
        assertEquals("EN_PROCESO", service.ejecucion("e1").estadoProcesamiento());
        assertFalse(service.ejecucion("e1").finalizada());
        var r = new Ruta(new Camion()); r.setId("r1"); r.setPlanificacionId("p1"); r.setEntregaIds(List.of("d1"));
        when(rutas.findByPlanificacionId("p1")).thenReturn(List.of(r)); p.setEstado("COMPLETADA");
        // Una entrega replanificada después sigue siendo pendiente en el resultado original.
        d2.setRutaId("otra-ruta");
        var resultado = service.ejecucion("e1");
        assertEquals("COMPLETADA", resultado.estadoProcesamiento()); assertTrue(resultado.finalizada());
        assertEquals(List.of(3L), resultado.donacionesSinSolicitud());
        assertEquals(1L, resultado.solicitudes().getFirst().donacionesAsignadas().getFirst().idDonacion());
        assertEquals(2L, service.solicitud("p1").donacionesPendientes().getFirst().idDonacion());
        p.setEstado("ENVIO_INCIERTO"); e.setEstado("ERROR");
        assertFalse(service.ejecucion("e1").finalizada());
        p.setEstado("FALLIDA");
        assertEquals("FINALIZADA_CON_ERRORES", service.ejecucion("e1").estadoProcesamiento());
    }

    @Test void bajaVinculaElParametroIdYConservaLaResolucionPorPatente() throws Exception {
        var service = mock(CamionService.class); var exclusion = mock(ExclusionPlanificacion.class);
        when(exclusion.ejecutar(eq("planificacion"), any())).thenAnswer(inv -> ((java.util.function.Supplier<?>) inv.getArgument(1)).get());
        var mvc = org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup(new CamionController(service, exclusion)).build();
        mvc.perform(delete("/logistica-service/camiones/c1")).andExpect(status().isOk());
        verify(service).eliminarPorIdOPatente("c1");
        var repo = mock(ICamionRepository.class); var camion = new Camion(); camion.setId("c1");
        when(repo.findByPatente("ABC123")).thenReturn(Optional.of(camion));
        new CamionService(repo, mock(IEntregaRepository.class), new ICamionMapperImpl()).eliminarPorIdOPatente("ABC123");
        verify(repo).delete(camion);
    }
}
