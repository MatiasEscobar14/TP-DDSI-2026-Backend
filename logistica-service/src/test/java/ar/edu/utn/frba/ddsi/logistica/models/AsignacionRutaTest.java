package ar.edu.utn.frba.ddsi.logistica.models;

import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.*;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.enums.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class AsignacionRutaTest {
    private Entrega entrega(String id) {
        Entrega entrega = new Entrega();
        entrega.setId(id);
        return entrega;
    }

    private Ruta ruta() {
        Ruta ruta = new Ruta(new Camion());
        ruta.setId("ruta-1");
        ruta.getCamionAsignado().reservar("plan", java.time.LocalDate.now());
        ruta.getCamionAsignado().confirmarAsignacion("plan", "ruta-1");
        return ruta;
    }

    @Test
    void asignacionConservaOrdenYNoIniciaTraslado() {
        Ruta ruta = ruta();
        Entrega primera = entrega("e1");
        Entrega segunda = entrega("e2");
        Donacion donacion = new Donacion();
        donacion.setEstado(EstadoDonacion.ASIGNACION_REALIZADA);
        primera.setDonacion(donacion);
        ruta.asignarEntregas(List.of(segunda, primera), "Planificador");
        assertEquals(List.of("e2", "e1"), ruta.getEntregaIds());
        assertEquals(1, segunda.getOrdenParada());
        assertEquals(2, primera.getOrdenParada());
        assertEquals(EstadoEntrega.ASIGNADA, primera.getEstado());
        assertEquals("ruta-1", primera.getRutaId());
        assertSame(ruta.getCamionAsignado(), primera.getCamionResponsable());
        assertNull(primera.getFechaInicioTraslado());
        assertEquals(EstadoDonacion.LISTA_PARA_ENTREGAR, donacion.getEstado());
        ruta.iniciarRuta("Chofer");
        assertEquals(EstadoEntrega.EN_TRASLADO, primera.getEstado());
        assertEquals(EstadoDonacion.EN_TRASLADO, donacion.getEstado());
    }

    @Test
    void rechazaDuplicadosSinAsignarParcialmente() {
        Ruta ruta = ruta();
        Entrega entrega = entrega("e1");
        assertThrows(IllegalStateException.class,
                () -> ruta.asignarEntregas(List.of(entrega, entrega), "Planificador"));
        assertEquals(EstadoEntrega.PENDIENTE, entrega.getEstado());
        assertTrue(ruta.getEntregas().isEmpty());
    }

    @Test
    void inicioInvalidoNoCambiaOtrasEntregas() {
        Ruta ruta = ruta();
        Entrega primera = entrega("e1");
        Entrega segunda = entrega("e2");
        ruta.asignarEntregas(List.of(primera, segunda), "Planificador");
        org.springframework.test.util.ReflectionTestUtils.setField(segunda, "estado", EstadoEntrega.NO_RECIBIDA);
        assertThrows(IllegalStateException.class, () -> ruta.iniciarRuta("Chofer"));
        assertEquals(EstadoEntrega.ASIGNADA, primera.getEstado());
        assertFalse(ruta.getEnCurso());
        assertNull(primera.getFechaInicioTraslado());
    }

    @Test
    void retornoAlDepositoPermiteNuevaAsignacionConservandoHistorial() {
        Ruta ruta = ruta();
        Entrega entrega = entrega("e1");
        ruta.asignarEntregas(List.of(entrega), "Planificador");
        ruta.iniciarRuta("Chofer");
        entrega.marcarNoRecibida("Cerrado", "Entidad");
        entrega.volverAPendiente("Volvió al depósito", "Admin");
        assertNull(entrega.getRutaId());
        assertNull(entrega.getCamionResponsable());
        assertNull(entrega.getOrdenParada());
        assertEquals(4, entrega.getHistorialEstados().size());
        entrega.asignarARuta("ruta-2", new Camion(), 1, "Planificador");
        assertEquals(EstadoEntrega.ASIGNADA, entrega.getEstado());
        assertEquals(5, entrega.getHistorialEstados().size());
    }

    @Test
    void pendienteNoPuedeIniciarTraslado() {
        Entrega entrega = entrega("e1");
        assertThrows(IllegalStateException.class,
                () -> entrega.iniciarTraslado(new Camion(), "Chofer"));
        assertEquals(EstadoEntrega.PENDIENTE, entrega.getEstado());
    }
}
