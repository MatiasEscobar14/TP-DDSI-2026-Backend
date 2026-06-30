package ar.edu.utn.frba.ddsi.logistica.dtos.output;

public record CamionDTO(
        Long idCamion,
        String patente,
        Integer capacidadVolumen,
        Integer altura,
        Integer capacidadCarga,
        Boolean estaEnDeposito
){}
