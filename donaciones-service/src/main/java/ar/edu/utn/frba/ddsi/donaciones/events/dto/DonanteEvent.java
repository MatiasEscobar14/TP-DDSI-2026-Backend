package ar.edu.utn.frba.ddsi.donaciones.events.dto;

import java.util.List;

public record DonanteEvent(String nombre, List<ContactoEvent> contactos, Long usuarioId) {
}
