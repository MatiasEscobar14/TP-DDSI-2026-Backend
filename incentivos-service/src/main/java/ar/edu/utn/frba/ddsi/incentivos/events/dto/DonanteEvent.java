package ar.edu.utn.frba.ddsi.incentivos.events.dto;

import java.util.List;

public record DonanteEvent(String nombre, List<ContactoEvent> contactos) {
}
