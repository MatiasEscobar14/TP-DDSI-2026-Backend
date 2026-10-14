package ar.edu.utn.frba.ddsi.incentivos.dto.insignias;

import java.time.LocalDate;

public record InsigniasResponse(
        String nombre,
        String descripcion,
        LocalDate fechaOtorgamiento
        ) {
}
