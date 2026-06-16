package ar.edu.utn.frba.ddsi.incentivos.events;

import ar.edu.utn.frba.ddsi.incentivos.events.dto.CumplimientoMisionDomainEvent;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.CambioCategoriaDomainEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class IncentivosEventListener {

    private final IncentivosEventPublisher eventPublisher;

    public IncentivosEventListener(IncentivosEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @EventListener
    public void handleCumplimientoMision(CumplimientoMisionDomainEvent event) {
        this.eventPublisher.publicarCumplimientoMision(event.getDonante(), event.getMision());
    }

    @EventListener
    public void handleCambioCategoria(CambioCategoriaDomainEvent event) {
        this.eventPublisher.publicarCambioCategoria(event.getDonante(), event.getCategoria());
    }
}
