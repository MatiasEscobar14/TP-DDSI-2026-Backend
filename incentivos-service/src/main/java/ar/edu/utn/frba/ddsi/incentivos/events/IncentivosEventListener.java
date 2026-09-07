package ar.edu.utn.frba.ddsi.incentivos.events;

import ar.edu.utn.frba.ddsi.incentivos.events.dto.CumplimientoMisionDomainEvent;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.CambioCategoriaDomainEvent;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.RegistroDonacionEvent;
import ar.edu.utn.frba.ddsi.incentivos.services.incentivos.IIncentivosService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class IncentivosEventListener {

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
        System.out.println("Evento recibido: REGISTRO_DONACION_CREADA");
        this.incentivosService.registrarDonacion(event);
    }
}
