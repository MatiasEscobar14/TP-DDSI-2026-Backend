package ar.edu.utn.frba.ddsi.notificaciones.dto;

import java.util.List;

public record DonanteRequest(String nombre, List<ContactoRequest> contactos) {
}
