package ar.edu.utn.frba.ddsi.incentivos.dto.output;

import ar.edu.utn.frba.ddsi.incentivos.dto.output.DonanteResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CumplimientoMisionResponse {
    private DonanteResponse donante;
    private String nombreMision;
}
