package ar.edu.utn.frba.ddsi.donaciones.events;

import ar.edu.utn.frba.ddsi.donaciones.events.dto.DonacionAsignadaDomainEvent;
import ar.edu.utn.frba.ddsi.donaciones.events.dto.InactividadDonanteDomainEvent;
import ar.edu.utn.frba.ddsi.donaciones.events.dto.CambioEstadoDonacionEvent;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IDonacionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class DonacionesEventListener {
    private static final Logger log =
            LoggerFactory.getLogger(DonacionesEventListener.class);

    private final DonacionesEventPublisher eventPublisher;
    private final IDonacionService donacionService;

    public DonacionesEventListener(DonacionesEventPublisher eventPublisher, IDonacionService donacionService) {
        this.eventPublisher = eventPublisher;
        this.donacionService = donacionService;
    }

    @EventListener
    public void handleInactividadDonante(InactividadDonanteDomainEvent event) {
        this.eventPublisher.publicarInactividadDonante(event.getNombre(), event.getContactos(), event.getUsuarioId());
    }

    @EventListener
    public void handleDonacionAsignada(DonacionAsignadaDomainEvent event) {
        this.eventPublisher.publicarDonacionAsignada(event.getDonacion(), event.getEntidadAsignada());
    }

    @EventListener
    public void handleCambioEstadoDonacion(CambioEstadoDonacionEvent event) {
        this.eventPublisher.publicarCambioEstadoDonacion(event);
    }

    @RabbitListener(queues = "${donaciones.queues.donacion-cambio-estado}")
    public void handleNuevoEstadoDonacion(CambioEstadoDonacionEvent event) {

        try {
            donacionService.nuevoEstado(event);
        } catch (Exception e) {
            log.error(
                    "!!! ERROR PROCESANDO EVENTO | eventId={}",
                    event.eventId(),
                    e
            );

            throw e;
        }
    }
}
