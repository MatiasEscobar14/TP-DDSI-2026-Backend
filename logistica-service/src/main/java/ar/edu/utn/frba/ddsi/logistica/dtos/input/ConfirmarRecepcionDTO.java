package ar.edu.utn.frba.ddsi.logistica.dtos.input;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public record ConfirmarRecepcionDTO(
    @NotNull(message = "Las fotos son obligatorias")
    List<FotoCreateDTO> fotos,

    String usuarioResponsable
){}
