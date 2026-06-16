package ar.edu.utn.frba.ddsi.incentivos.events;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import lombok.Getter;

@Getter
public class CumplimientoMisionEvent {
    private final Donante donante;
    private final String mision;

    public CumplimientoMisionEvent(Donante donante, String mision) {
        this.donante = donante;
        this.mision = mision;
    }
}
