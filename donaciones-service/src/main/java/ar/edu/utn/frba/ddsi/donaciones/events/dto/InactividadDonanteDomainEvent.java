package ar.edu.utn.frba.ddsi.donaciones.events.dto;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Contacto;
import lombok.Getter;
import java.util.List;

@Getter
public class InactividadDonanteDomainEvent {
    private final String nombre;
    private final List<Contacto> contactos;

    public InactividadDonanteDomainEvent(String nombre, List<Contacto> contactos) {
        this.nombre = nombre;
        this.contactos = contactos;
    }
}
