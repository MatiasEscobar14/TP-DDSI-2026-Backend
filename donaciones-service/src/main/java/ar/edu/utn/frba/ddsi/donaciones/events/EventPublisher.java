package ar.edu.utn.frba.ddsi.donaciones.events;

import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class EventPublisher {
    private static final org.slf4j.Logger log = LoggerFactory.getLogger(EventPublisher.class);
    private final RabbitTemplate rabbitTemplate;
    //TODO: Crear el repositorio de EventoPublicado

    public EventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Retryable(
            value = AmqpException.class,
            maxAttempts = 5,
            backoff = @Backoff(
                    delay = 1000,
                    multiplier = 2
            )
    )
    public void publicar(Object event, String exchange, String routingKey, UUID eventId, TipoEventoPublicado eventType) {

        rabbitTemplate.convertAndSend(
                exchange,
                routingKey,
                event
        );

        //TODO: Crear y persistir EventoPublicado
        /*eventoPublicado.save(
                new EventoPublicado(
                        event.eventId(),
                        TipoEventoPublicado.REGISTRO_DONACION_CREADA,
                        LocalDateTime.now()
                )
        );*/

        log.info(
                "Evento publicado correctamente: type={}, eventId={}",
                eventType,
                eventId
        );
    }

    @Recover
    public void recuperar(AmqpException ex, Object event, String exchange, String routingKey, UUID eventId, TipoEventoPublicado eventType) {

        log.error(
                "No se pudo publicar el evento después de {} intentos: " +
                        "type={}, eventId={}",
                5,
                eventType,
                eventId,
                ex
        );
    }
}
