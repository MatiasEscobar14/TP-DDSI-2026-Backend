package ar.edu.utn.frba.ddsi.donaciones.mappers.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.output.ResultadoMatchmakingDTO;
import ar.edu.utn.frba.ddsi.donaciones.mappers.IMatchmakingMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Matchmaking.ResultadoMatchmaking;
import org.springframework.stereotype.Component;

@Component
public class MatchmakingMapper implements IMatchmakingMapper {

    @Override
    public ResultadoMatchmakingDTO toDTO(ResultadoMatchmaking entidad) {
        if (entidad == null) return null;
        return new ResultadoMatchmakingDTO(entidad.getIdDonacion(),entidad.getNecesidadesResultado());

    }
}
