package ar.edu.utn.frba.ddsi.donaciones.exceptions;

public class BusinessException extends RuntimeException {
    private final String codigo;

    public BusinessException(String message) {
      this("REGLA_NEGOCIO", message);
    }

    public BusinessException(String codigo, String message) {
      super(message);
      this.codigo = codigo;
    }

    public String getCodigo() {
      return codigo;
    }
}
