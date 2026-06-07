package ar.edu.utn.frba.ddsi.donaciones.dto.output;

import lombok.Data;

import java.util.List;
@Data
public class ResultadoMatchmakingDTO {
    Long idDonacion;
    List<String> necesidadesDescripciones;
}
