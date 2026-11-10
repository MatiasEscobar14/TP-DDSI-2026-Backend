package ar.edu.utn.frba.ddsi.logistica.validators;

import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoEntrega;

public class EstadoEntregaValidator {
  public static boolean esTransicionValida(EstadoEntrega actual, EstadoEntrega nuevo) {
    if (actual == null || nuevo == null) return false;
    return switch (actual) {
      case PENDIENTE -> nuevo == EstadoEntrega.ASIGNADA;

      case ASIGNADA -> nuevo == EstadoEntrega.EN_TRASLADO;

      case EN_TRASLADO -> nuevo == EstadoEntrega.ENTREGADA || nuevo == EstadoEntrega.NO_RECIBIDA;

      case NO_RECIBIDA -> nuevo == EstadoEntrega.PENDIENTE;

      default -> false;
    };
  }
}
