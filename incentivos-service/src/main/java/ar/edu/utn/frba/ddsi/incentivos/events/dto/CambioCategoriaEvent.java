package ar.edu.utn.frba.ddsi.incentivos.events.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CambioCategoriaEvent {
    private DonanteEvent donante;
    private String nuevaCategoria;
}
