package ar.edu.utn.frba.ddsi.logistica.dtos.input;

import jakarta.validation.constraints.NotNull;

public record VolverPendienteDTO(
    @NotNull(message = "La observación es obligatoria")
    String observacion,

    String usuarioResponsable
){}
