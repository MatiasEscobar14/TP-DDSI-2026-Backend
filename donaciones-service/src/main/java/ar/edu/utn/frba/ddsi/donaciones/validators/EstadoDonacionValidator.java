package ar.edu.utn.frba.ddsi.donaciones.validators;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;

public class EstadoDonacionValidator {

  public static boolean esTransicionValida(EstadoDonacion actual, EstadoDonacion nuevo) {

    return switch (actual) {
      case EN_DEPOSITO -> nuevo == EstadoDonacion.ASIGNACION_REALIZADA || nuevo == EstadoDonacion.VENCIDA;

      case ASIGNACION_REALIZADA -> nuevo == EstadoDonacion.LISTA_PARA_ENTREGAR;

      case LISTA_PARA_ENTREGAR -> nuevo == EstadoDonacion.EN_TRASLADO;

      case EN_TRASLADO -> nuevo == EstadoDonacion.ENTREGADA || nuevo == EstadoDonacion.ENTREGA_FALLIDA;

      case ENTREGA_FALLIDA -> nuevo == EstadoDonacion.EN_DEPOSITO;

      default -> false;
    };
  }
}
