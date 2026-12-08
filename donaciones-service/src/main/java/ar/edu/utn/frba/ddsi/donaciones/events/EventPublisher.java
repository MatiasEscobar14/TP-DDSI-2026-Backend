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
    private final tools.jackson.databind.ObjectMapper json = new tools.jackson.databind.ObjectMapper();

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
    @org.springframework.transaction.annotation.Transactional
    public void publicar(Object event, String exchange, String routingKey, UUID eventId, TipoEventoPublicado eventType) {
        if (event instanceof ar.edu.utn.frba.ddsi.donaciones.events.dto.CambioEstadoDonacionEvent) {
            if (eventoPublicadoRepository.findByEventoId(eventId).isPresent()) return;
            var pendiente = new EventoPublicado(eventId, eventType, LocalDateTime.now());
            pendiente.setPayload(json.writeValueAsString(event));
            pendiente.setExchangeDestino(exchange); pendiente.setRoutingKey(routingKey); pendiente.setPendiente(true);
            eventoPublicadoRepository.save(pendiente);
            return;
        }

        rabbitTemplate.convertAndSend(
                exchange,
                routingKey,
                event
        );

        eventoPublicadoRepository.save(
                new EventoPublicado(
                        eventId,
                        eventType,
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
    @org.springframework.scheduling.annotation.Scheduled(fixedDelayString = "${donaciones.estados.reintento-ms:5000}")
    public void publicarPendientes() {
        for (var pendiente : eventoPublicadoRepository.findTop50ByPendienteTrueOrderByFechaPublicacionAsc()) {
            try {
                var event = json.readValue(pendiente.getPayload(), ar.edu.utn.frba.ddsi.donaciones.events.dto.CambioEstadoDonacionEvent.class);
                var correlacion = new org.springframework.amqp.rabbit.connection.CorrelationData(UUID.randomUUID().toString());
                rabbitTemplate.convertAndSend(pendiente.getExchangeDestino(), pendiente.getRoutingKey(), event, message -> {
                    message.getMessageProperties().setMessageId(event.eventId().toString());
                    message.getMessageProperties().setDeliveryMode(org.springframework.amqp.core.MessageDeliveryMode.PERSISTENT);
                    return message;
                }, correlacion);
                var confirm = correlacion.getFuture().get(10, java.util.concurrent.TimeUnit.SECONDS);
                if (!confirm.ack() || correlacion.getReturned() != null) throw new IllegalStateException("Publicación no confirmada");
                pendiente.setPendiente(false); pendiente.setFechaPublicacion(LocalDateTime.now());
                eventoPublicadoRepository.save(pendiente);
            } catch (Exception ex) {
                if (ex instanceof InterruptedException) Thread.currentThread().interrupt();
                log.warn("Cambio de estado pendiente de publicación: {}", pendiente.getEventoId());
                return;
            }
        }
    }
}
