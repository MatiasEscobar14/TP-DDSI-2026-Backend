package ar.edu.utn.frba.ddsi.donaciones.dto.input.matchmaking;

import jakarta.validation.constraints.NotNull;

public record ConfirmarAsignacionDTO(
    @NotNull(message = "La necesidad elegida es obligatoria")
    Long necesidadId
){}