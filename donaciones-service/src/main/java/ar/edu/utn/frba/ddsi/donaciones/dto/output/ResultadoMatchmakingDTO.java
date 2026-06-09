package ar.edu.utn.frba.ddsi.donaciones.dto.output;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Necesidad;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
@Data
@AllArgsConstructor
public class ResultadoMatchmakingDTO {
    Long idDonacion;
    List<Necesidad> necesidades;
}
