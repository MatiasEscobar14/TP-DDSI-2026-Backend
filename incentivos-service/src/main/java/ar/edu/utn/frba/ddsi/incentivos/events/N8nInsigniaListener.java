package ar.edu.utn.frba.ddsi.incentivos.events;

import ar.edu.utn.frba.ddsi.incentivos.dto.NotificationInsigniaRequest;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.CumplimientoMisionDomainEvent;
import ar.edu.utn.frba.ddsi.incentivos.services.n8n.N8nService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class N8nInsigniaListener {
    private final N8nService n8nService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publicarNuevaInsignia(CumplimientoMisionDomainEvent evento) {
        if (evento.getInsignia() == null) return;
        try {
            n8nService.notificarNuevaInsignia(new NotificationInsigniaRequest(evento.getInsignia()));
        } catch (RuntimeException ex) {
            // La insignia ya está confirmada; no provocar reentregas del mensaje por un fallo de n8n.
            log.warn("No se pudo iniciar la publicación en n8n de la insignia {}",
                    evento.getInsignia().getId(), ex);
        }
    }
}
