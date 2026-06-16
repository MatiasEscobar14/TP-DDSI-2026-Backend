package ar.edu.utn.frba.ddsi.donaciones.events.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class AsignacionDonanteEvent {
    private DonanteEvent donante;
    private DonacionEvent donacion;
}
