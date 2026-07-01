package ar.edu.utn.frba.ddsi.logistica.events;

import ar.edu.utn.frba.ddsi.logistica.events.dto.DonacionRegistradaEvent;
import ar.edu.utn.frba.ddsi.logistica.events.dto.EntregaExitosaEvent;
import ar.edu.utn.frba.ddsi.logistica.events.dto.EntregaFallidaEvent;
import ar.edu.utn.frba.ddsi.logistica.events.dto.InicioRutaEvent;
import ar.edu.utn.frba.ddsi.logistica.services.interfaces.IDonacionService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class LogisticaEventListener {
    private final LogisticaEventPublisher eventPublisher;
    private final IDonacionService donacionService;

    public LogisticaEventListener(LogisticaEventPublisher eventPublisher, IDonacionService donacionService) {
        this.eventPublisher = eventPublisher;
        this.donacionService = donacionService;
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

    @RabbitListener(queues = "${logistica.queues.donacion-registrada}")
    public void handleDonacionRegistrada(DonacionRegistradaEvent donacionRegistradaEvent){
        this.donacionService.registrarDonacion(donacionRegistradaEvent);
    }
}
