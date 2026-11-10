package ar.edu.utn.frba.ddsi.logistica.models;

import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoCamion;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class CamionPlanificacionTest {
    @Test void cicloCompleto() {
        var camion = new Camion();
        assertTrue(camion.isDisponible());
        camion.reservar("solicitud", LocalDate.of(2026, 11, 11));
        assertFalse(camion.isDisponible());
        assertEquals(EstadoCamion.RESERVADO, camion.getEstado());
        assertThrows(IllegalStateException.class, () -> camion.reservar("otra", LocalDate.now()));
        camion.confirmarAsignacion("solicitud", "ruta");
        assertEquals(EstadoCamion.ASIGNADO, camion.getEstado());
        assertThrows(IllegalStateException.class, () -> camion.iniciarRecorrido("otra"));
        camion.iniciarRecorrido("ruta");
        assertEquals(EstadoCamion.EN_RECORRIDO, camion.getEstado());
        assertFalse(camion.getEstaEnDeposito());
        camion.registrarRegresoAlDeposito();
        assertTrue(camion.isDisponible());
        assertNull(camion.getPlanificacionId());
        assertNull(camion.getRutaAsignadaId());
        assertNull(camion.getJornadaReservada());
    }

    @Test void noLiberaReservaAjenaNiCamionAsignado() {
        var camion = new Camion();
        camion.reservar("solicitud", LocalDate.now());
        assertThrows(IllegalStateException.class, () -> camion.liberarReserva("otra"));
        camion.liberarReserva("solicitud");
        assertTrue(camion.isDisponible());
        camion.reservar("solicitud", LocalDate.now());
        camion.confirmarAsignacion("solicitud", "ruta");
        assertThrows(IllegalStateException.class, () -> camion.liberarReserva("solicitud"));
    }

    @Test void mantenimientoImpidePlanificacion() {
        var camion = new Camion();
        camion.ponerFueraDeServicio();
        assertFalse(camion.isDisponible());
        assertThrows(IllegalStateException.class, () -> camion.reservar("s", LocalDate.now()));
        camion.habilitar();
        assertTrue(camion.isDisponible());
        camion.setEstaEnDeposito(false);
        assertFalse(camion.isDisponible());
    }
}
