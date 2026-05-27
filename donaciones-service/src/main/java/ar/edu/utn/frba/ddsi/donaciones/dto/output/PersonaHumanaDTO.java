package ar.edu.utn.frba.ddsi.donaciones.dto.output;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.ContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.Genero;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoDoc;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;

public record PersonaHumanaDTO(
    Long id,
    String nombre,
    String apellido,
    LocalDate fechaDeNacimiento,
    TipoDoc tipoDocumento,
    String nroDocumento,
    Genero genero,
    List<ContactoDTO> contactos
) {}
