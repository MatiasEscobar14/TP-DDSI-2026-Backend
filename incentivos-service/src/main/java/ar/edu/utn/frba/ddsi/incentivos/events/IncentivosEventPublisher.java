package ar.edu.utn.frba.ddsi.incentivos.events;

import ar.edu.utn.frba.ddsi.incentivos.events.dto.CambioCategoriaEvent;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.ContactoEvent;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.CumplimientoMisionEvent;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.DonanteEvent;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class IncentivosEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(IncentivosEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKeyCumplimientoMision;
    private final String routingKeyCambioCategoria;

    public IncentivosEventPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${incentivos.exchange.eventos}") String exchange,
            @Value("${incentivos.routing-keys.cumplimiento-mision}") String routingKeyCumplimientoMision,
            @Value("${incentivos.routing-keys.cambio-categoria}") String routingKeyCambioCategoria
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKeyCumplimientoMision = routingKeyCumplimientoMision;
        this.routingKeyCambioCategoria = routingKeyCambioCategoria;
    }

    public void publicarCumplimientoMision(Donante donante, String mision) {
        DonanteEvent donanteEvent = mapearADonanteEvent(donante);
        CumplimientoMisionEvent event = new CumplimientoMisionEvent(donanteEvent, mision);
        try {
            rabbitTemplate.convertAndSend(exchange, routingKeyCumplimientoMision, event);
            log.info("Evento CumplimientoMision publicado: donante={} mision={}", donante.getNombre(), mision);
        } catch (AmqpException ex) {
            log.error("Error publicando CumplimientoMision para donante={}: {}", donante.getNombre(), ex.getMessage(), ex);
        }
    }

    public void publicarCambioCategoria(Donante donante, String categoria) {
        DonanteEvent donanteEvent = mapearADonanteEvent(donante);
        CambioCategoriaEvent event = new CambioCategoriaEvent(donanteEvent, categoria);
        try {
            rabbitTemplate.convertAndSend(exchange, routingKeyCambioCategoria, event);
            log.info("Evento CambioCategoria publicado: donante={} categoria={}", donante.getNombre(), categoria);
        } catch (AmqpException ex) {
            log.error("Error publicando CambioCategoria para donante={}: {}", donante.getNombre(), ex.getMessage(), ex);
        }
    }

    private DonanteEvent mapearADonanteEvent(Donante donante) {
        List<ContactoEvent> contactos = donante.getContactos().stream()
                .map(c -> new ContactoEvent(c.getTipoContacto().toString(), c.getDetalle(), c.getEsPredeterminado()))
                .collect(Collectors.toList());
        return new DonanteEvent(donante.getNombre(), contactos);
    }
}
