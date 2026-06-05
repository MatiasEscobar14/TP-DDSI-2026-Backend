package ar.edu.utn.frba.ddsi.donaciones.dto.output;

import java.util.List;

public record EntidadResponse(String razonSocial, List<ContactoResponse> contactos) {
}
