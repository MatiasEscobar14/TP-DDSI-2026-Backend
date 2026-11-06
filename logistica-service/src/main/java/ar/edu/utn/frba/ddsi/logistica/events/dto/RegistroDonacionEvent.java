package ar.edu.utn.frba.ddsi.logistica.events.dto;

import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Bien;

import java.util.List;
import java.util.UUID;


public record RegistroDonacionEvent(
        UUID eventId,
        Long registroDonacionId
){}
