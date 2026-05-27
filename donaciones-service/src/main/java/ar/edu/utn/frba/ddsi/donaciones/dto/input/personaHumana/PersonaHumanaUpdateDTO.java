package ar.edu.utn.frba.ddsi.donaciones.dto.input.personaHumana;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.ContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.Genero;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;

public record PersonaHumanaUpdateDTO(
    String nombre,
    String apellido,
    LocalDate fechaDeNacimiento,
    Genero genero,
    List<@Valid ContactoDTO> contactos
) {}
