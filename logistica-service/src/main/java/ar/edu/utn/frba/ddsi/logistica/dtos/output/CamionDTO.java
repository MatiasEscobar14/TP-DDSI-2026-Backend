package ar.edu.utn.frba.ddsi.logistica.dtos.output;

public record CamionDTO(
        String idCamion,
        String patente,
        Double capacidadVolumen,
        Double altura,
        Double capacidadCarga,
        Boolean estaEnDeposito,
        String chofer,
        String descripcionDonacion,
        Double latitud,
        Double longitud
){}
