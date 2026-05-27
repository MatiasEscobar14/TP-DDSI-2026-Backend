package ar.edu.utn.frba.ddsi.donaciones.dto.output;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.Unidad;
import java.time.LocalDate;

public record BienDTO(
    Long id,
    String descripcion,
    String categoria,
    String subCategoria,
    Boolean estaUsado,
    LocalDate fechaVencimiento,
    Unidad unidad,
    Integer cantidad
) {}
