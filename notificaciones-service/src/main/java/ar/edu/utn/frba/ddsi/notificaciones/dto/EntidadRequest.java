package ar.edu.utn.frba.ddsi.notificaciones.dto;

import java.util.List;

public record EntidadRequest(String razonSocial, List<ContactoRequest> contactos) {
}
