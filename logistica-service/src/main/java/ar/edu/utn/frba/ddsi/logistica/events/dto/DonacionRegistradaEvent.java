package ar.edu.utn.frba.ddsi.logistica.events.dto;

import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Bien;

import java.util.List;


public record DonacionRegistradaEvent(
     Long donacionId,
     Long donanteId,
     Long entidadAsignadaId,
     String estado,
     List<Bien> bienes
){}
