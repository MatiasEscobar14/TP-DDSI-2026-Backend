package ar.edu.utn.frba.ddsi.logistica.models;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.validators.EstadoEntregaValidator;
import org.junit.jupiter.api.Test;

public class EstadoEntregaValidatorTest {

    @Test
    void pendienteAEnTrasladoEsInvalido() {
      assertFalse(EstadoEntregaValidator.esTransicionValida(EstadoEntrega.PENDIENTE, EstadoEntrega.EN_TRASLADO));
    }

    @Test
    void enTrasladoAEntregadaEsValido() {
      assertTrue(EstadoEntregaValidator.esTransicionValida(EstadoEntrega.EN_TRASLADO, EstadoEntrega.ENTREGADA));
    }

    @Test
    void enTrasladoANoRecibidaEsValido() {
      assertTrue(EstadoEntregaValidator.esTransicionValida(EstadoEntrega.EN_TRASLADO, EstadoEntrega.NO_RECIBIDA));
    }

    @Test
    void noRecibidaAPendienteEsValido() {
      assertTrue(EstadoEntregaValidator.esTransicionValida(EstadoEntrega.NO_RECIBIDA, EstadoEntrega.PENDIENTE));
    }

    @Test
    void pendienteAEntregadaEsInvalido() {
      assertFalse(EstadoEntregaValidator.esTransicionValida(EstadoEntrega.PENDIENTE, EstadoEntrega.ENTREGADA));
    }

    @Test
    void entregadaAPendienteEsInvalido() {
      assertFalse(EstadoEntregaValidator.esTransicionValida(EstadoEntrega.ENTREGADA, EstadoEntrega.PENDIENTE));
    }

    @Test void pendienteAAsignadaYAsignadaATrasladoSonValidas() {
      assertTrue(EstadoEntregaValidator.esTransicionValida(EstadoEntrega.PENDIENTE, EstadoEntrega.ASIGNADA));
      assertTrue(EstadoEntregaValidator.esTransicionValida(EstadoEntrega.ASIGNADA, EstadoEntrega.EN_TRASLADO));
    }

    @Test void estadosNulosSonInvalidos() {
      assertFalse(EstadoEntregaValidator.esTransicionValida(null, EstadoEntrega.PENDIENTE));
      assertFalse(EstadoEntregaValidator.esTransicionValida(EstadoEntrega.PENDIENTE, null));
    }
}
