package ar.edu.utn.frba.ddsi.donaciones.dto.input;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.Unidad;
import java.time.LocalDate;

public record BienCreateDTO(
    String descripcion,
    Long subCategoriaId,
    Boolean estaUsado,
    LocalDate fechaVencimiento,
    Unidad unidad,
    Integer cantidad
) {
}
