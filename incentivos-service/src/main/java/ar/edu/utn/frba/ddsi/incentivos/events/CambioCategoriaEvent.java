package ar.edu.utn.frba.ddsi.incentivos.events;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import lombok.Getter;

@Getter
public class CambioCategoriaEvent {
    private final Donante donante;
    private final String categoria;

    public CambioCategoriaEvent(Donante donante, String categoria) {
        this.donante = donante;
        this.categoria = categoria;
    }
}
