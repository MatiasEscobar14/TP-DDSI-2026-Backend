package ar.edu.utn.frba.ddsi.logistica.events;

import ar.edu.utn.frba.ddsi.logistica.events.dto.EntregaExitosaEvent;
import ar.edu.utn.frba.ddsi.logistica.events.dto.EntregaFallidaEvent;
import ar.edu.utn.frba.ddsi.logistica.events.dto.InicioRutaEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class LogisticaEventListener {
    private final LogisticaEventPublisher eventPublisher;

    public LogisticaEventListener(LogisticaEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @EventListener
    public void handleInicioRuta(InicioRutaEvent inicioRutaEvent) {
        this.eventPublisher.publicarInicioRuta(inicioRutaEvent);
    }

    @EventListener
    public void handleEntregaExitosa(EntregaExitosaEvent entregaExitosaEvent) {
        this.eventPublisher.publicarEntregaExitosa(entregaExitosaEvent);
    }

    @EventListener
    public void handleEntregaFallida(EntregaFallidaEvent entregaFallidaEvent) {
        this.eventPublisher.publicarEntregaFallida(entregaFallidaEvent);
    }
}
