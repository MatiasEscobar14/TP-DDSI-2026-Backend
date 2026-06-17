package ar.edu.utn.frba.ddsi.incentivos.dto.insignias;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@AllArgsConstructor
@Getter @Setter
public class InsigniasResponse {
    private String nombre;
    private LocalDate fechaOtorgamiento;
    private String descripcion;
}
