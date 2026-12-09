package ar.edu.utn.frba.ddsi.donaciones.events.dto;
import java.util.UUID;
import java.time.LocalDateTime;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;

/** Campos originales conservados. La secuencia es propia del servicio indicado por origen. */
public record CambioEstadoDonacionEvent(UUID eventId, Long registroDonacionId, Long donacionId,
        EstadoDonacion estadoDonacion, Long entidadBeneficiariaId, LocalDateTime fechaEntrega,
        Long secuencia, String origen, LocalDateTime fechaCambio) {
    public CambioEstadoDonacionEvent(UUID eventId, Long registroDonacionId, Long donacionId, EstadoDonacion estadoDonacion) {
        this(eventId, registroDonacionId, donacionId, estadoDonacion, null, null, null, null, null);
    }
}
