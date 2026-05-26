package ar.edu.utn.frba.ddsi.donaciones.dto.output;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.ContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.RepresentanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.Rubro;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoDoc;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoOrganizacion;
import java.util.List;

public record PersonaJuridicaDTO(
    Long id,
    String razonSocial,
    TipoOrganizacion tipoOrganizacion,
    Rubro rubro,
    TipoDoc tipoDocumento,
    String nroDocumento,
    List<ContactoDTO> contactos,
    List<RepresentanteDTO> representantes
) {}
