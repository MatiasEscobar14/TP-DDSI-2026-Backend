package ar.edu.utn.frba.ddsi.donaciones.events;

import ar.edu.utn.frba.ddsi.donaciones.events.dto.DonacionAsignadaDomainEvent;
import ar.edu.utn.frba.ddsi.donaciones.events.dto.InactividadDonanteDomainEvent;
import ar.edu.utn.frba.ddsi.donaciones.events.dto.RegistroDonacionCreadoEvent;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.RegistroDonacion;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class DonacionesEventListener {

    private final DonacionesEventPublisher eventPublisher;

    public DonacionesEventListener(DonacionesEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @EventListener
    public void handleInactividadDonante(InactividadDonanteDomainEvent event) {
        this.eventPublisher.publicarInactividadDonante(event.getNombre(), event.getContactos());
    }

    @EventListener
    public void handleDonacionAsignada(DonacionAsignadaDomainEvent event) {
        this.eventPublisher.publicarDonacionAsignada(event.getDonacion(), event.getEntidadAsignada());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleRegistroDonacionCreada(RegistroDonacionCreadoEvent event) {
        this.eventPublisher.publicarDonacionCreada(event);
    }
}
