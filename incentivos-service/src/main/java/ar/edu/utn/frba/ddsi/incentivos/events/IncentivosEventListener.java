package ar.edu.utn.frba.ddsi.incentivos.events;

import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.DonacionRequest;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.CumplimientoMisionDomainEvent;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.CambioCategoriaDomainEvent;
import ar.edu.utn.frba.ddsi.incentivos.services.IIncentivosService;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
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
    public void handleDonacionRegistrada(DonacionRequest donacionRequest) {
        this.incentivosService.registrarDonacion(donacionRequest);
    }
}
