package ar.edu.utn.frba.ddsi.donaciones.mappers.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.output.ResultadoMatchmakingDTO;
import ar.edu.utn.frba.ddsi.donaciones.mappers.IMatchmakingMapper;
import ar.edu.utn.frba.ddsi.donaciones.mappers.INecesidadMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Matchmaking.ResultadoMatchmaking;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MatchmakingMapper implements IMatchmakingMapper {

    private final INecesidadMapper necesidadMapper;

    @Override
    public ResultadoMatchmakingDTO toDTO(ResultadoMatchmaking entidad) {
        if (entidad == null) return null;
        return new ResultadoMatchmakingDTO(entidad.getIdDonacion(),
                entidad.getNecesidadesResultado().stream().map(necesidadMapper::toDTO).toList());
    }
}
