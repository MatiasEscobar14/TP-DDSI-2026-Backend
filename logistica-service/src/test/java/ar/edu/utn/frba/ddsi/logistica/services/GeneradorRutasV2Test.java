package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.client.*;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.DonacionPlanificacionDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.DonacionPlanificacionDTO.*;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.*;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.*;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoCamion;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.*;
import ar.edu.utn.frba.ddsi.logistica.services.impl.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClientException;
import java.time.*;
import java.util.*;
import java.util.stream.IntStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class GeneradorRutasV2Test {
    private final IDonacionesClient donaciones = mock(IDonacionesClient.class);
    private final PlanificadorExternoClient proveedor = mock(PlanificadorExternoClient.class);
    private final ICamionRepository camiones = mock(ICamionRepository.class);
    private final IEntregaRepository entregas = mock(IEntregaRepository.class);
    private final IPlanificacionRutasRepository planes = mock(IPlanificacionRutasRepository.class);
    private final IDepositoRepository depositos = mock(IDepositoRepository.class);
    private final Map<String, Entrega> entregasGuardadas = new HashMap<>();
    private final Map<String, PlanificacionRutas> planesGuardados = new HashMap<>();
    private final GeneradorRutasV2 service = new GeneradorRutasV2(donaciones, proveedor,
            new PreparadorEntregaPlanificacion(), camiones, entregas, planes, depositos);
    private List<Camion> flota;

    @BeforeEach void preparar() {
        for (var entry : Map.of("zona", "America/Argentina/Buenos_Aires", "horaInicio", "08:00", "horaFin", "18:00").entrySet()) {
            ReflectionTestUtils.setField(service, entry.getKey(), entry.getValue());
        }
        var ubicacion = new ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Ubicacion();
        ubicacion.setDireccion("Depósito 123");
        ubicacion.setLatitud("-34.6");
        ubicacion.setLongitud("-58.4");
        Deposito deposito = new Deposito();
        deposito.setId("deposito-1");
        deposito.setNombre("Depósito central");
        deposito.setUbicacion(ubicacion);
        when(depositos.findAll()).thenReturn(List.of(deposito));
        flota = IntStream.range(0, 20).mapToObj(i -> {
            Camion c = new Camion(); c.setId("C" + i); c.setCapacidadCarga(1000.0); c.setCapacidadVolumen(10.0); return c;
        }).toList();
        when(camiones.findAll()).thenReturn(flota);
        when(camiones.findById(anyString())).thenAnswer(inv -> flota.stream().filter(c -> c.getId().equals(inv.getArgument(0))).findFirst());
        when(entregas.findByIdDonacion(anyLong())).thenAnswer(inv -> entregasGuardadas.values().stream()
                .filter(e -> e.getIdDonacion().equals(inv.getArgument(0))).findFirst());
        when(entregas.findById(anyString())).thenAnswer(inv -> Optional.ofNullable(entregasGuardadas.get(inv.getArgument(0))));
        when(entregas.save(any())).thenAnswer(inv -> {
            Entrega entrega = inv.getArgument(0); entregasGuardadas.put(entrega.getId(), entrega); return entrega;
        });
        when(planes.save(any())).thenAnswer(inv -> {
            PlanificacionRutas plan = inv.getArgument(0); planesGuardados.put(plan.getId(), plan); return plan;
        });
        when(planes.findById(anyString())).thenAnswer(inv -> Optional.ofNullable(planesGuardados.get(inv.getArgument(0))));
        when(proveedor.solicitar(any())).thenAnswer(inv -> {
            PlanRouteDTO payload = inv.getArgument(0);
            return new PlanRouteResponseDTO(payload.requestId(), "PENDING", null, null, null, null);
        });
    }

    private List<DonacionPlanificacionDTO> donaciones(int cantidad) {
        return IntStream.rangeClosed(1, cantidad).mapToObj(i -> new DonacionPlanificacionDTO((long)i,
                List.of(new BienPlanificacionDTO((long)i, "Arroz", "KILOGRAMO", 500, null, 1.0)),
                "Donante", "ASIGNACION_REALIZADA",
                new EntidadAsignadaPlanificacionDTO(1L, "Entidad", "CABA", "CABA", -34.6, -58.4, "Calle 123"))).toList();
    }

    @Test void divideLotesSinReutilizarCamionesYConvierteHorarioAUTC() {
        when(donaciones.obtenerDonacionesAsignadas()).thenReturn(donaciones(101));
        service.planificar();
        var payloads = ArgumentCaptor.forClass(PlanRouteDTO.class);
        verify(proveedor, times(2)).solicitar(payloads.capture());
        var primero = payloads.getAllValues().get(0);
        var segundo = payloads.getAllValues().get(1);
        assertEquals("Depósito 123", primero.warehouse().address());
        assertEquals(-34.6, primero.warehouse().latitude());
        assertEquals(-58.4, primero.warehouse().longitude());
        assertEquals(100, primero.deliveries().size());
        assertEquals(1, segundo.deliveries().size());
        assertEquals(10, primero.trucks().size());
        assertEquals(10, segundo.trucks().size());
        assertTrue(Collections.disjoint(primero.trucks(), segundo.trucks()));
        assertNotEquals(primero.requestId(), segundo.requestId());
        assertDoesNotThrow(() -> UUID.fromString(primero.requestId()));
        assertEquals(11, Instant.parse(primero.timeWindow().start()).atOffset(ZoneOffset.UTC).getHour());
        assertTrue(flota.stream().allMatch(c -> c.getEstado() == EstadoCamion.RESERVADO));
    }

    @Test void envioInciertoNoVuelveAEnviarLasMismasEntregas() {
        when(donaciones.obtenerDonacionesAsignadas()).thenReturn(donaciones(1));
        doThrow(new RestClientException("Timeout")).when(proveedor).solicitar(any());
        assertThrows(RestClientException.class, service::planificar);
        assertEquals("ENVIO_INCIERTO", planesGuardados.values().iterator().next().getEstado());
        service.planificar();
        verify(proveedor).solicitar(any());
    }

    @Test void cronSoloDisparaLaPlanificacion() {
        var generador = mock(EjecutarPlanificacionService.class);
        var cron = new ar.edu.utn.frba.ddsi.logistica.crons.GeneradorRutasCron(generador);
        cron.planificarProximaJornada();
        verify(generador).solicitar();
    }

    @Test void noPlanificaSinDeposito() {
        when(depositos.findAll()).thenReturn(List.of());
        assertThrows(IllegalStateException.class, service::planificar);
        verifyNoInteractions(donaciones, proveedor);
    }

    @Test void noEligeArbitrariamenteEntreVariosDepositos() {
        when(depositos.findAll()).thenReturn(List.of(new Deposito(), new Deposito()));
        assertThrows(IllegalStateException.class, service::planificar);
        verifyNoInteractions(donaciones, proveedor);
    }

    @Test void noPlanificaConDepositoSinUbicacion() {
        when(depositos.findAll()).thenReturn(List.of(new Deposito()));
        assertThrows(IllegalStateException.class, service::planificar);
        verifyNoInteractions(donaciones, proveedor);
    }
}
