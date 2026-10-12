package ar.edu.utn.frba.ddsi.autenticacion_service.exceptions;

public class UsuarioExistenteException extends RuntimeException {

    public UsuarioExistenteException(String mensaje) {
        super(mensaje);
    }
}
