package ar.edu.utn.frba.ddsi.logistica.dtos.output;

public record CamionDTO(
        String idCamion,
        String patente,
        Integer capacidadVolumen,
        Integer altura,
        Integer capacidadCarga,
        Boolean estaEnDeposito,
        String chofer,
        String descripcionDonacion
){}
