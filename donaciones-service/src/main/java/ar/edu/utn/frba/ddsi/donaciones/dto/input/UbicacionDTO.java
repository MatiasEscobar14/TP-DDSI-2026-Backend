package ar.edu.utn.frba.ddsi.donaciones.dto.input;

import jakarta.validation.constraints.NotBlank;

public record UbicacionDTO(
    @NotBlank(message = "El país es obligatorio")
    String pais,

    @NotBlank(message = "La provincia es obligatoria")
    String provincia,

    @NotBlank(message = "La ciudad es obligatoria")
    String ciudad,

    @NotBlank(message = "El código postal es obligatorio")
    String codigoPostal,

    @NotBlank(message = "La dirección es obligatoria")
    String direccion,

    String latitud,

    String longitud
){}
