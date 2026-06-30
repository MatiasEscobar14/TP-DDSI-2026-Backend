package ar.edu.utn.frba.ddsi.logistica.dtos.input;

public record CamionCreateDTO(
        String patente,
        Integer capacidadVolumen,
        Integer altura,
        Integer capacidadCarga
){}
