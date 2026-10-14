package ar.edu.utn.frba.ddsi.donaciones.dto.input;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.Unidad;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

/**
 * estaUsado y fechaVencimiento son obligatorios segun la categoria de la subcategoria
 * (requiereEstado / perecedera): lo valida DonacionService.
 * indiceFoto: posicion de la foto del bien en la parte "fotos" del alta multipart (null si no tiene).
 */
public record BienCreateDTO(
    @NotBlank(message = "La descripción del bien es obligatoria")
    String descripcion,
    @NotNull(message = "La subcategoría del bien es obligatoria")
    Long subCategoriaId,
    Boolean estaUsado,
    LocalDate fechaVencimiento,
    @NotNull(message = "La unidad del bien es obligatoria")
    Unidad unidad,
    @NotNull(message = "La cantidad del bien es obligatoria")
    @Positive(message = "La cantidad del bien debe ser mayor a 0")
    Integer cantidad,
    Integer indiceFoto
) {
}
