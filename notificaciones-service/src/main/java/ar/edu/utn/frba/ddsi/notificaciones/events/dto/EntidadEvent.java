package ar.edu.utn.frba.ddsi.notificaciones.events.dto;

import java.util.List;

public record EntidadEvent(String razonSocial, List<ContactoDTO> contactos, Long usuarioId) {
}
