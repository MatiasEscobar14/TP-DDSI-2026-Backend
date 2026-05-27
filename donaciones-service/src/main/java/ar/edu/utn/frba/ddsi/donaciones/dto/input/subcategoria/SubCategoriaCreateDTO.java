package ar.edu.utn.frba.ddsi.donaciones.dto.input.subcategoria;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SubCategoriaCreateDTO(
    @NotBlank(message = "El nombre de la subcategoría es obligatorio")
    String nombre,

    @NotNull(message = "La categoría es obligatoria")
    Long categoriaId
){}
