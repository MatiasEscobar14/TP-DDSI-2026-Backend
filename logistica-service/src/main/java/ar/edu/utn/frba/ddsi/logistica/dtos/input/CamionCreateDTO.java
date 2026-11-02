package ar.edu.utn.frba.ddsi.logistica.dtos.input;

public record CamionCreateDTO(
        String codigo,
        String patente,
        Double capacidadVolumen,
        Double altura,
        Double capacidadCarga
){}
