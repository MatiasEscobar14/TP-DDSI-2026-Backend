package ar.edu.utn.frba.ddsi.donaciones.dto.input;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoContacto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ContactoDTO(
    @NotBlank(message = "El detalle del contacto es obligatorio")
    String detalle,

    @NotNull(message = "El tipo de contacto es obligatorio")
    TipoContacto tipoContacto,

    @NotNull(message = "Debe indicar si es predeterminado")
    Boolean esPredeterminado
){}
