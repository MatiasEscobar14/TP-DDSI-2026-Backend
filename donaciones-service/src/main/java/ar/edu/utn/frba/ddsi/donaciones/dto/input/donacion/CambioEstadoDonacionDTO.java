package ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import jakarta.validation.constraints.NotNull;

public record CambioEstadoDonacionDTO(
    @NotNull(message = "El nuevo estado es obligatorio")
    EstadoDonacion nuevoEstado,

    String observacion,

    String usuarioResponsable
){}
