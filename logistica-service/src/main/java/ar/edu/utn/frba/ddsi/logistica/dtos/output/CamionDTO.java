package ar.edu.utn.frba.ddsi.logistica.dtos.output;

import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoCamion;

public record CamionDTO(
        String idCamion,
        String patente,
        Integer capacidadVolumen,
        Integer altura,
        Integer capacidadCarga,
        Boolean estaEnDeposito,
        EstadoCamion estado,
        Boolean disponible
) {
    public CamionDTO(String idCamion, String patente, Integer capacidadVolumen, Integer altura,
                     Integer capacidadCarga, Boolean estaEnDeposito) {
        this(idCamion, patente, capacidadVolumen, altura, capacidadCarga, estaEnDeposito,
                EstadoCamion.DISPONIBLE,
                Boolean.TRUE.equals(estaEnDeposito));
    }
}
