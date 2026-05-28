package ar.edu.utn.frba.ddsi.donaciones.dto.output;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class AsignacionDonanteResponse {
    private DonanteResponse donante;
    private DonacionResponse donacion;
}
