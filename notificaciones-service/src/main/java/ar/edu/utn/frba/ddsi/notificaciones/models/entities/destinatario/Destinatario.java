package ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario;

import java.util.List;

public record Destinatario(String nombre, List<Contacto> contactos) {
}
