package ar.edu.utn.frba.ddsi.donaciones.dto.input.categoria;

import jakarta.validation.constraints.NotBlank;

public record CategoriaCreateDTO(
    @NotBlank(message = "El nombre de la categoría es obligatorio")
    String nombre
) {}
