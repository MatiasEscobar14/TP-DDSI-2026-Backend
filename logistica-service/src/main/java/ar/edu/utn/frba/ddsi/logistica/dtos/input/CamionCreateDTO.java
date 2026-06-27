package ar.edu.utn.frba.ddsi.logistica.dtos.input;

public record CamionCreateDTO(
        Long idCamion,
        String patente,
        Integer capacidadVolumen,
        Integer altura,
        Integer capacidadCarga) {}
