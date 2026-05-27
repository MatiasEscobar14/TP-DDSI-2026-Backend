package ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.BienCreateDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record DonacionCreateDTO(
    @NotBlank(message = "La descripción es obligatoria")
    String descripcion,

    @NotEmpty(message = "La donación debe contener al menos un bien")
    List<@Valid BienCreateDTO> bienes,

    Long donanteHumanoId,

    Long donanteJuridicoId
) {}
