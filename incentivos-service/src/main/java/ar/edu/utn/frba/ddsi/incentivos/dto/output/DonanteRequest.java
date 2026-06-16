package ar.edu.utn.frba.ddsi.incentivos.dto.output;

import java.util.List;

public record DonanteRequest(String nombre, List<ContactoRequest> contactos) {
}
