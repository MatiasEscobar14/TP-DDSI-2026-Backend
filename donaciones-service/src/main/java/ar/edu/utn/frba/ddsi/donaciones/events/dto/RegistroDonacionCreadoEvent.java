package ar.edu.utn.frba.ddsi.donaciones.events.dto;

import java.util.UUID;

public record RegistroDonacionCreadoEvent(
        UUID eventId,
        Long registroDonacionId
        ) {}
