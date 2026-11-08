package ar.edu.utn.frba.ddsi.donaciones.events.dto;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;

import java.util.UUID;

public record CambioEstadoDonacionEvent(
        UUID eventId,
        Long registroDonacionId,
        Long donacionId,
        EstadoDonacion estadoDonacion
        ) {}
