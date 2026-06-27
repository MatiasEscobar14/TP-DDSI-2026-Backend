package ar.edu.utn.frba.ddsi.logistica.dtos.input;

import java.util.List;

public record RutaCreateDTO(
        Long idCamion,
        List<Long> idEntregas) {

}
