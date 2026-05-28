package ar.edu.utn.frba.ddsi.incentivos.dto.output;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CambioCategoriaResponse {
    private DonanteResponse donante;
    private String nuevaCategoria;
}
