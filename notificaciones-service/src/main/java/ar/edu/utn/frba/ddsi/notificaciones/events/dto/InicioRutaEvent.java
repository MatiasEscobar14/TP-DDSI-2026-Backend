package ar.edu.utn.frba.ddsi.notificaciones.events.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class InicioRutaEvent {
    private List<DonanteEvent> donantes;
    private List<EntidadEvent> entidades;
    private String linkMapa;
    private String eventId;
    public InicioRutaEvent(List<DonanteEvent> donantes, List<EntidadEvent> entidades, String linkMapa) {
        this(donantes, entidades, linkMapa, null);
    }
}
