package ar.edu.utn.frba.ddsi.logistica.events.dto;
import java.util.List;
public record EntidadEvent(String razonSocial, List<ContactoDTO> contactos, Long usuarioId) {
    public EntidadEvent(String nombre, List<ContactoDTO> contactos) { this(nombre, contactos, null); }
}
