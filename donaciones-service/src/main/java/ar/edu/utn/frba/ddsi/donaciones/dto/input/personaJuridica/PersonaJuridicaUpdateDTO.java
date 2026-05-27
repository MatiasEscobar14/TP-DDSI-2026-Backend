package ar.edu.utn.frba.ddsi.donaciones.dto.input.personaJuridica;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.ContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.RepresentanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoOrganizacion;
import jakarta.validation.Valid;
import java.util.List;

public record PersonaJuridicaUpdateDTO(
    String razonSocial,

    TipoOrganizacion tipoOrganizacion,

    List<@Valid ContactoDTO> contactos,

    List<@Valid RepresentanteDTO> representantes
) {}
