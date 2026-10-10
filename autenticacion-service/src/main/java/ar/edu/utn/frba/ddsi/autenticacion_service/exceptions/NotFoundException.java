package ar.edu.utn.frba.ddsi.autenticacion_service.exceptions;

public class NotFoundException extends RuntimeException {

    public NotFoundException(String mensaje) {
        super(mensaje);
    }

    public NotFoundException(String entidad, String identificador) {
        super(String.format("No se encontro %s con identificador: %s", entidad, identificador));
    }
}
