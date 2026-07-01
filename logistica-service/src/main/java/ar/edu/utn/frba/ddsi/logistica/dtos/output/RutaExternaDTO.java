package ar.edu.utn.frba.ddsi.logistica.dtos.output;

import java.util.List;

public record RutaExternaDTO(
        Long idCamion,
        List<DestinoDTO> destinos
) {}