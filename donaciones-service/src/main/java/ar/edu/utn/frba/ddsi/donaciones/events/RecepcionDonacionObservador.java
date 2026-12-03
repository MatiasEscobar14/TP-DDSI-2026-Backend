package ar.edu.utn.frba.ddsi.donaciones.events;

import ar.edu.utn.frba.ddsi.donaciones.events.dto.RecepcionDonacionConfirmada;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
public class RecepcionDonacionObservador {

  // Sin @Async: conserva el contexto de la solicitud para correlacionar logs y trazas.
  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void registrar(RecepcionDonacionConfirmada evento) {
    log.info("flujo=recepcion_donacion resultado=confirmada registroDonacionId={} "
            + "cantidadBienes={} cantidadFotos={} cantidadDonaciones={} eventId={}",
        evento.registroDonacionId(), evento.cantidadBienes(), evento.cantidadFotos(),
        evento.donacionIds().size(), evento.eventId());
    evento.donacionIds().forEach(id ->
        log.info("flujo=recepcion_donacion resultado=segmento_confirmado "
                + "registroDonacionId={} donacionId={} estado=EN_DEPOSITO eventId={}",
            evento.registroDonacionId(), id, evento.eventId()));
  }
}
