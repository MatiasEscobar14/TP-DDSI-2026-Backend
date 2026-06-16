package ar.edu.utn.frba.ddsi.donaciones.dto.output;

import java.util.List;

public record EntidadRequest(String razonSocial, List<ContactoRequest> contactos) {
}
