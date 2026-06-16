package ar.edu.utn.frba.ddsi.incentivos.events.dto;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import lombok.Getter;

@Getter
public class CumplimientoMisionDomainEvent {
    private final Donante donante;
    private final String mision;

    public CumplimientoMisionDomainEvent(Donante donante, String mision) {
        this.donante = donante;
        this.mision = mision;
    }
}
