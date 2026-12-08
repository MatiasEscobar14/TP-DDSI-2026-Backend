package ar.edu.utn.frba.ddsi.logistica.events.dto;
import java.util.List;
public record DonanteEvent(String nombre, List<ContactoDTO> contactos, Long usuarioId) {
    public DonanteEvent(String nombre, List<ContactoDTO> contactos) { this(nombre, contactos, null); }
}
