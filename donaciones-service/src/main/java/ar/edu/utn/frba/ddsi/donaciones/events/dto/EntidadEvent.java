package ar.edu.utn.frba.ddsi.donaciones.events.dto;

import java.util.List;

public record EntidadEvent(String razonSocial, List<ContactoEvent> contactos, Long usuarioId) {
}
