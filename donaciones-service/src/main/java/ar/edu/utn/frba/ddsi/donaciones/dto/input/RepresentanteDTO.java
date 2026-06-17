package ar.edu.utn.frba.ddsi.donaciones.dto.input;

import jakarta.validation.constraints.NotBlank;

public record RepresentanteDTO(

    @NotBlank(message = "El nombre del representante es obligatorio")
    String nombre,

    @NotBlank(message = "El apellido del representante es obligatorio")
    String apellido,

    @NotBlank(message = "El cargo del representante es obligatorio")
    String cargo,

    @NotBlank(message = "El teléfono del representante es obligatorio")
    String telefono
) {}
