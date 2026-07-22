package ar.edu.utn.frba.ddsi.logistica.dtos.input;

public record CamionCreateDTO(
        String codigo,
        String patente,
        Integer capacidadVolumen,
        Integer altura,
        Integer capacidadCarga
){}
