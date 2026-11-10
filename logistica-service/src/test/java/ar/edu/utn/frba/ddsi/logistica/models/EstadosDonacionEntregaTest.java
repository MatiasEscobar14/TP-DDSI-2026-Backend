package ar.edu.utn.frba.ddsi.logistica.models;

import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.*;
import ar.edu.utn.frba.ddsi.logistica.models.enums.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class EstadosDonacionEntregaTest {
    private Entrega entrega;
    private Donacion donacion;
    private Camion camion;

    @BeforeEach void preparar() {
        donacion = new Donacion();
        donacion.setEstado(EstadoDonacion.ASIGNACION_REALIZADA);
        entrega = new Entrega();
        entrega.setDonacion(donacion);
        camion = new Camion();
    }

    @Test void crearEntregaPendienteNoModificaAsignacionDeDonacion() {
        assertEquals(EstadoEntrega.PENDIENTE, entrega.getEstado());
        assertEquals(EstadoDonacion.ASIGNACION_REALIZADA, donacion.getEstado());
    }

    @Test void entregaAsignadaDejaDonacionListaYElInicioLasPoneEnTraslado() {
        entrega.asignarARuta("ruta", camion, 1, "Planificador");
        assertEquals(EstadoEntrega.ASIGNADA, entrega.getEstado());
        assertEquals(EstadoDonacion.LISTA_PARA_ENTREGAR, donacion.getEstado());
        entrega.iniciarTraslado(camion, "Chofer");
        assertEquals(EstadoEntrega.EN_TRASLADO, entrega.getEstado());
        assertEquals(EstadoDonacion.EN_TRASLADO, donacion.getEstado());
    }

    @Test void recepcionConfirmaEntregaYDonacion() {
        entrega.asignarARuta("ruta", camion, 1, "Planificador");
        entrega.iniciarTraslado(camion, "Chofer");
        entrega.confirmarRecepcion(List.of(new Foto()), "Entidad");
        assertEquals(EstadoEntrega.ENTREGADA, entrega.getEstado());
        assertEquals(EstadoDonacion.ENTREGADA, donacion.getEstado());
    }

    @Test void noRecibidaYRetornoActualizanAmbosEstados() {
        entrega.asignarARuta("ruta", camion, 1, "Planificador");
        entrega.iniciarTraslado(camion, "Chofer");
        entrega.marcarNoRecibida("Cerrado", "Entidad");
        assertEquals(EstadoEntrega.NO_RECIBIDA, entrega.getEstado());
        assertEquals(EstadoDonacion.ENTREGA_FALLIDA, donacion.getEstado());
        entrega.volverAPendiente("Regresó al depósito", "Admin");
        assertEquals(EstadoEntrega.PENDIENTE, entrega.getEstado());
        assertEquals(EstadoDonacion.EN_DEPOSITO, donacion.getEstado());
    }

    @Test void operacionInvalidaNoCambiaLaDonacion() {
        assertThrows(IllegalStateException.class,
                () -> entrega.iniciarTraslado(camion, "Chofer"));
        assertEquals(EstadoEntrega.PENDIENTE, entrega.getEstado());
        assertEquals(EstadoDonacion.ASIGNACION_REALIZADA, donacion.getEstado());
    }

    @Test void donacionInvalidaImpideAsignarSinCambiarLaEntrega() {
        Donacion vencida = new Donacion();
        vencida.setEstado(EstadoDonacion.VENCIDA);
        entrega.setDonacion(vencida);
        assertThrows(IllegalStateException.class,
                () -> entrega.asignarARuta("ruta", camion, 1, "Planificador"));
        assertEquals(EstadoEntrega.PENDIENTE, entrega.getEstado());
        assertEquals(EstadoDonacion.VENCIDA, vencida.getEstado());
        assertNull(entrega.getRutaId());
        assertNull(entrega.getCamionResponsable());
        assertTrue(entrega.getHistorialEstados().isEmpty());
    }

    @Test void rutaValidaTodasLasDonacionesAntesDeAsignarLaPrimera() {
        entrega.setId("e1");
        Entrega segunda = new Entrega();
        segunda.setId("e2");
        Donacion enDeposito = new Donacion();
        enDeposito.setEstado(EstadoDonacion.EN_DEPOSITO);
        segunda.setDonacion(enDeposito);
        Ruta ruta = new Ruta(camion);
        ruta.setId("ruta");
        assertThrows(IllegalStateException.class,
                () -> ruta.asignarEntregas(List.of(entrega, segunda), "Planificador"));
        assertEquals(EstadoEntrega.PENDIENTE, entrega.getEstado());
        assertEquals(EstadoDonacion.ASIGNACION_REALIZADA, donacion.getEstado());
        assertTrue(ruta.getEntregas().isEmpty());
    }

    @Test void setterDeDonacionNoPermiteSaltarEstados() {
        assertThrows(IllegalStateException.class, () -> donacion.setEstado(EstadoDonacion.ENTREGADA));
        assertEquals(EstadoDonacion.ASIGNACION_REALIZADA, donacion.getEstado());
    }

    @Test void retornoNecesitaNuevaAsignacionAntesDeOtraRuta() {
        entrega.asignarARuta("ruta", camion, 1, "Planificador");
        entrega.iniciarTraslado(camion, "Chofer");
        entrega.marcarNoRecibida("Cerrado", "Entidad");
        entrega.volverAPendiente("Volvió", "Admin");
        assertThrows(IllegalStateException.class,
                () -> entrega.asignarARuta("otra", camion, 1, "Planificador"));
        donacion.setEstado(EstadoDonacion.ASIGNACION_REALIZADA);
        entrega.asignarARuta("otra", camion, 1, "Planificador");
        assertEquals(EstadoEntrega.ASIGNADA, entrega.getEstado());
        assertEquals(EstadoDonacion.LISTA_PARA_ENTREGAR, donacion.getEstado());
    }
}
