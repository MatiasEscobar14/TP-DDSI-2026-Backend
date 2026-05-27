package ar.edu.utn.frba.ddsi.incentivos.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter @Setter
public class MisionesResponse {
    private String nombre;
    private Integer cantidad;
}
