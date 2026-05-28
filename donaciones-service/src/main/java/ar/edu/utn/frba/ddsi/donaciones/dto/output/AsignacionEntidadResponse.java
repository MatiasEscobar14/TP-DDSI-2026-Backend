package ar.edu.utn.frba.ddsi.donaciones.dto.output;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class AsignacionEntidadResponse {
    private EntidadResponse entidad;
    private DonacionResponse donacion;
}
