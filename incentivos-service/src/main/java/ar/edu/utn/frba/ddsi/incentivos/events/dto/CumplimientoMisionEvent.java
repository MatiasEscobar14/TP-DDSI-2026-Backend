package ar.edu.utn.frba.ddsi.incentivos.events.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CumplimientoMisionEvent {
    private DonanteEvent donante;
    private String nombreMision;
    private Long donanteId;
    private ar.edu.utn.frba.ddsi.incentivos.dto.insignias.InsigniasResponse insignia;

    public CumplimientoMisionEvent(DonanteEvent donante, String nombreMision) {
        this(donante, nombreMision, null, null);
    }
}
