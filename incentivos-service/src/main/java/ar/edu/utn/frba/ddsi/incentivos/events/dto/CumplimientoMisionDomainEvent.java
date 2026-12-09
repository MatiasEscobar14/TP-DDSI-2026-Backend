package ar.edu.utn.frba.ddsi.incentivos.events.dto;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import lombok.Getter;

@Getter
public class CumplimientoMisionDomainEvent {
    private final Donante donante;
    private final String mision;
    private final ar.edu.utn.frba.ddsi.incentivos.models.entities.Insignia insignia;

    public CumplimientoMisionDomainEvent(Donante donante, String mision) {
        this(donante, mision, null);
    }

    public CumplimientoMisionDomainEvent(Donante donante, String mision,
            ar.edu.utn.frba.ddsi.incentivos.models.entities.Insignia insignia) {
        this.insignia = insignia;
        this.donante = donante;
        this.mision = mision;
    }
}
