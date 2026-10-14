package ar.edu.utn.frba.ddsi.notificaciones.events.dto;

import java.util.List;

public record DonanteEvent(String nombre, List<ContactoDTO> contactos, Long usuarioId) {
}
