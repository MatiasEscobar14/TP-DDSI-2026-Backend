package ar.edu.utn.frba.ddsi.donaciones.dto.input.entidadBeneficiaria;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.ContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.UbicacionDTO;
import jakarta.validation.Valid;
import java.util.List;

public record EntidadUpdateDTO(
    String razonSocial,

    @Valid
    UbicacionDTO ubicacion,

    List<@Valid ContactoDTO> contactosRepresentantes
){}
