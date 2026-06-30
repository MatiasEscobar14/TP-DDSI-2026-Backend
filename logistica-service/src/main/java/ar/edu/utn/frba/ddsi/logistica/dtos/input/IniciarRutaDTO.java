package ar.edu.utn.frba.ddsi.logistica.dtos.input;

import jakarta.validation.constraints.NotNull;

public record IniciarRutaDTO(
    @NotNull
    String usuarioResponsable
){}
