package ar.edu.utn.frba.ddsi.incentivos.events;

import ar.edu.utn.frba.ddsi.incentivos.events.dto.CumplimientoMisionDomainEvent;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.CambioCategoriaDomainEvent;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.RegistroDonacionEvent;
import ar.edu.utn.frba.ddsi.incentivos.services.incentivos.IIncentivosService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class IncentivosEventListener {

    private static final Logger log =
            LoggerFactory.getLogger(IncentivosEventListener.class);

    private final IncentivosEventPublisher eventPublisher;
    private final IIncentivosService incentivosService;

    public IncentivosEventListener(IncentivosEventPublisher eventPublisher, IIncentivosService incentivosService) {
        this.eventPublisher = eventPublisher;
        this.incentivosService = incentivosService;
    }

    @EventListener
    public void handleCumplimientoMision(CumplimientoMisionDomainEvent event) {
        this.eventPublisher.publicarCumplimientoMision(event.getDonante(), event.getMision());
    }

    @EventListener
    public void handleCambioCategoria(CambioCategoriaDomainEvent event) {
        this.eventPublisher.publicarCambioCategoria(event.getDonante(), event.getCategoria());
    }


    @RabbitListener(queues = "${incentivos.queues.donacion-registrada}")
    public void handleDonacionRegistrada(RegistroDonacionEvent event) {
        log.info(
                ">>> EVENTO RECIBIDO | eventId={} | registroDonacionId={}",
                event.eventId(),
                event.registroDonacionId()
        );

        try {
            incentivosService.registrarDonacion(event);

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
