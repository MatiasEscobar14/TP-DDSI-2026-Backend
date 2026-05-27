package ar.edu.utn.frba.ddsi.donaciones.dto.input.personaHumana;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.ContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.Genero;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoDoc;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

public record PersonaHumanaCreateDTO(
    @NotBlank(message = "El nombre es obligatorio")
    String nombre,

    @NotBlank(message = "El apellido es obligatorio")
    String apellido,

    @NotNull(message = "La fecha de nacimiento es obligatoria")
    LocalDate fechaDeNacimiento,

    @NotNull(message = "El tipo de documento es obligatorio")
    TipoDoc tipoDocumento,

    @NotBlank(message = "El número de documento es obligatorio")
    String nroDocumento,

    @NotNull(message = "El género es obligatorio")
    Genero genero,

    @NotEmpty(message = "Debe ingresar al menos un contacto")
    List<@Valid ContactoDTO> contactos
) {}
