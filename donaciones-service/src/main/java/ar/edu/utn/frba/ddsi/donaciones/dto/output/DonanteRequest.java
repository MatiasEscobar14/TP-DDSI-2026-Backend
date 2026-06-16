package ar.edu.utn.frba.ddsi.donaciones.dto.output;

import java.util.List;

public record DonanteRequest(String nombre, List<ContactoRequest> contactos) {
}
