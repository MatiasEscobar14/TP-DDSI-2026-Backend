package ar.edu.utn.frba.ddsi.donaciones.events;

import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IEventoPublicadoRepository;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class EventPublisher {
    private static final org.slf4j.Logger log = LoggerFactory.getLogger(EventPublisher.class);
    private final RabbitTemplate rabbitTemplate;
    private final IEventoPublicadoRepository eventoPublicadoRepository;

    public EventPublisher(RabbitTemplate rabbitTemplate, IEventoPublicadoRepository eventoPublicadoRepository) {
        this.rabbitTemplate = rabbitTemplate;
        this.eventoPublicadoRepository = eventoPublicadoRepository;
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
        eventoPublicadoRepository.save(
                new EventoPublicado(
                        eventId,
                        TipoEventoPublicado.REGISTRO_DONACION_CREADA,
                        LocalDateTime.now()
                )
        );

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
