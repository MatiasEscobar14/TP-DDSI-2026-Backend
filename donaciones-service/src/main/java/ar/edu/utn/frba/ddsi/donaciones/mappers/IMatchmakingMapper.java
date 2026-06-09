package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.output.ResultadoMatchmakingDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Matchmaking.ResultadoMatchmaking;

public interface IMatchmakingMapper {
    ResultadoMatchmakingDTO toDTO(ResultadoMatchmaking entidad);
}
