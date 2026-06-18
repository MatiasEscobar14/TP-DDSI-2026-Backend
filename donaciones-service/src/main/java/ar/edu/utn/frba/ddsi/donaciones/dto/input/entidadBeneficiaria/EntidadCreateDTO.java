package ar.edu.utn.frba.ddsi.donaciones.dto.input.entidadBeneficiaria;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.ContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.UbicacionDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record EntidadCreateDTO(
    @NotBlank(message = "La razón social es obligatoria")
    String razonSocial,

    @NotNull(message = "El domicilio es obligatorio")
    @Valid
    UbicacionDTO ubicacion,

    @NotEmpty(message = "Debe tener al menos un contacto")
    List<@Valid ContactoDTO> contactosRepresentantes
){}
