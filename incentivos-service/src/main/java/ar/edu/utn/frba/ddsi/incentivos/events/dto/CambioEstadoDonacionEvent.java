package ar.edu.utn.frba.ddsi.incentivos.events.dto;
import java.util.UUID;
import java.time.LocalDateTime;

/** Campos originales conservados. La secuencia es propia del servicio indicado por origen. */
public record CambioEstadoDonacionEvent(UUID eventId, Long registroDonacionId, Long donacionId,
        String estadoDonacion, Long entidadBeneficiariaId, LocalDateTime fechaEntrega,
        Long secuencia, String origen, LocalDateTime fechaCambio) {
    public CambioEstadoDonacionEvent(UUID eventId, Long registroDonacionId, Long donacionId, String estadoDonacion) {
        this(eventId, registroDonacionId, donacionId, estadoDonacion, null, null, null, null, null);
    }
}
