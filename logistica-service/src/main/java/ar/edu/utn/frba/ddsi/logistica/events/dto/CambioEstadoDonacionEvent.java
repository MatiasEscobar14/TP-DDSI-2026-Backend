package ar.edu.utn.frba.ddsi.logistica.events.dto;

import java.util.UUID;


public record CambioEstadoDonacionEvent(
        UUID eventId,
        Long registroDonacionId,
        Long donacionId,
        String estadoDonacion
) {}
