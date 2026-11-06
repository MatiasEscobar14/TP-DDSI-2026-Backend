package ar.edu.utn.frba.ddsi.logistica.events;

import ar.edu.utn.frba.ddsi.logistica.events.dto.RegistroDonacionEvent;
import ar.edu.utn.frba.ddsi.logistica.events.dto.EntregaExitosaEvent;
import ar.edu.utn.frba.ddsi.logistica.events.dto.EntregaFallidaEvent;
import ar.edu.utn.frba.ddsi.logistica.events.dto.InicioRutaEvent;
import ar.edu.utn.frba.ddsi.logistica.services.interfaces.IDonacionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class LogisticaEventListener {
    private final LogisticaEventPublisher eventPublisher;
    private final IDonacionService donacionService;
    private static final Logger log =
            LoggerFactory.getLogger(LogisticaEventListener.class);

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
    public void handleDonacionRegistrada(RegistroDonacionEvent event){
        log.info(
                ">>> EVENTO RECIBIDO | eventId={} | registroDonacionId={}",
                event.eventId(),
                event.registroDonacionId()
        );

        try {
            donacionService.registrarDonacion(event);

            log.info(
                    "<<< EVENTO PROCESADO | eventId={}",
                    event.eventId()
            );
        } catch (Exception e) {
            log.error(
                    "!!! ERROR PROCESANDO EVENTO | eventId={} | registroDonacionId={}",
                    event.eventId(),
                    event.registroDonacionId(),
                    e
            );

            throw e;
        }
    }
}
