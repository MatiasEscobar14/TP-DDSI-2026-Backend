package ar.edu.utn.frba.ddsi.logistica.dtos.output;

import java.util.List;

public record RutaDTO(
        Long id,
        String camionPatente,
        List<EntregaDTO> entregas,
        Boolean enCurso) {
}
