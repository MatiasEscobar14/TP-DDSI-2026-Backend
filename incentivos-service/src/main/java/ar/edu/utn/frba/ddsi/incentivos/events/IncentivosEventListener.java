package ar.edu.utn.frba.ddsi.incentivos.events;

import ar.edu.utn.frba.ddsi.incentivos.events.dto.CumplimientoMisionDomainEvent;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.CambioCategoriaDomainEvent;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.CambioEstadoDonacionEvent;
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
        this.eventPublisher.publicarCumplimientoMision(event.getDonante(), event.getMision(), event.getInsignia());
    }

    @EventListener
    public void handleCambioCategoria(CambioCategoriaDomainEvent event) {
        this.eventPublisher.publicarCambioCategoria(event.getDonante(), event.getCategoria());
    }


    @org.springframework.beans.factory.annotation.Value("${incentivos.routing-keys.logistica-cambio-estado}")
    private String routingLogistica;

    @RabbitListener(queues = "${incentivos.queues.donacion-cambio-estado}", containerFactory = "incentivosListenerContainerFactory")
    public void recibirCambioEstado(CambioEstadoDonacionEvent event,
            @org.springframework.messaging.handler.annotation.Header(org.springframework.amqp.support.AmqpHeaders.RECEIVED_ROUTING_KEY) String routingKey) {
        if (!routingLogistica.equals(routingKey)) handleCambioEstadoDonacion(event);
    }

    public void handleCambioEstadoDonacion(CambioEstadoDonacionEvent event) {

        log.info("flujo=incentivos_donacion resultado=recibido eventId={} registroDonacionId={} donacionId={} estado={}",
                event.eventId(), event.registroDonacionId(), event.donacionId(), event.estadoDonacion());
        try {
            incentivosService.registrarCambioEstadoDonacion(event);
        } catch (Exception e) {
            log.error(
                    "flujo=incentivos_donacion resultado=fallido eventId={} registroDonacionId={} donacionId={} estado={}",
                    event.eventId(), event.registroDonacionId(), event.donacionId(), event.estadoDonacion(),
                    e
            );

            throw e;
        }
    }

}
