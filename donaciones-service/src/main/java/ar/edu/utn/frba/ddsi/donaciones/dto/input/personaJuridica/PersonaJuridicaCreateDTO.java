package ar.edu.utn.frba.ddsi.donaciones.dto.input.personaJuridica;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.ContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.RepresentanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.Rubro;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoDoc;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoOrganizacion;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record PersonaJuridicaCreateDTO(
    @NotBlank(message = "La razón social es obligatoria")
    String razonSocial,

    @NotNull(message = "El tipo de organización es obligatorio")
    TipoOrganizacion tipoOrganizacion,

    @NotNull(message = "El rubro es obligatorio")
    Rubro rubro,

    @NotNull(message = "El tipo de documento es obligatorio")
    TipoDoc tipoDocumento,

    @NotBlank(message = "El número de documento es obligatorio")
    String nroDocumento,

    @NotEmpty(message = "Debe ingresar al menos un contacto")
    List<@Valid ContactoDTO> contactos,

    @NotEmpty(message = "Debe ingresar al menos un representante")
    List<@Valid RepresentanteDTO> representantes
) {}
