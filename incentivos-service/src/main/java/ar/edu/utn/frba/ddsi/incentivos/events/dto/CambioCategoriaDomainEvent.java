package ar.edu.utn.frba.ddsi.incentivos.events.dto;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import lombok.Getter;

@Getter
public class CambioCategoriaDomainEvent {
    private final Donante donante;
    private final String categoria;

    public CambioCategoriaDomainEvent(Donante donante, String categoria) {
        this.donante = donante;
        this.categoria = categoria;
    }
}
