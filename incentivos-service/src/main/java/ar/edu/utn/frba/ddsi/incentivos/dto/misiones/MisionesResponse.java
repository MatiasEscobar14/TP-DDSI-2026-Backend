package ar.edu.utn.frba.ddsi.incentivos.dto.misiones;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@AllArgsConstructor
@Getter @Setter
public class MisionesResponse {
    private String nombre;
    private Integer cantidadNecesaria;
    private LocalDateTime fechaDeCompletada;
}
