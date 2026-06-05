package ar.edu.utn.frba.ddsi.incentivos.dto.output;

import java.util.List;

public record DonanteResponse(String nombre, List<ContactoResponse> contactos) {
}
