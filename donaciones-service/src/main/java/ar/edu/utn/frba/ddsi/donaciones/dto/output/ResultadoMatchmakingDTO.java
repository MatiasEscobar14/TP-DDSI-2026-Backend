package ar.edu.utn.frba.ddsi.donaciones.dto.output;

import java.util.List;

public record ResultadoMatchmakingDTO(
    Long idDonacion,
    List<NecesidadDTO> necesidades
) {}
