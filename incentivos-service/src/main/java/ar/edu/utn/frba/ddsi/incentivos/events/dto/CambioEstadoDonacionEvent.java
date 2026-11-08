package ar.edu.utn.frba.ddsi.incentivos.events.dto;

import java.util.UUID;

public record RegistroDonacionEvent(
        UUID eventId,
        Long registroDonacionId,
        Long donacionId,
        String estadoDonacion
) {
}
