package ar.edu.utn.frba.ddsi.donaciones.events;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Contacto;
import lombok.Getter;
import java.util.List;

@Getter
public class InactividadDonanteEvent {
    private final String nombre;
    private final List<Contacto> contactos;

    public InactividadDonanteEvent(String nombre, List<Contacto> contactos) {
        this.nombre = nombre;
        this.contactos = contactos;
    }
}
