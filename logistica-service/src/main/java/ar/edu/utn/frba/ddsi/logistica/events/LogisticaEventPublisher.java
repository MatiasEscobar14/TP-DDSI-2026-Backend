package ar.edu.utn.frba.ddsi.logistica.events;

import ar.edu.utn.frba.ddsi.logistica.events.dto.CambioEstadoDonacionEvent;
import ar.edu.utn.frba.ddsi.logistica.events.dto.EntregaExitosaEvent;
import ar.edu.utn.frba.ddsi.logistica.events.dto.EntregaFallidaEvent;
import ar.edu.utn.frba.ddsi.logistica.events.dto.InicioRutaEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class LogisticaEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(LogisticaEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKeyInicioRuta;
    private final String routingKeyEntregaExitosa;
    private final String routingKeyEntregaFallida;
    private final String routingKeyCambioEstado;

    public LogisticaEventPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${logistica.exchange.eventos}") String exchange,
            @Value("${logistica.routing-keys.inicio-ruta}") String routingKeyInicioRuta,
            @Value("${logistica.routing-keys.entrega-exitosa}") String routingKeyEntregaExitosa,
            @Value("${logistica.routing-keys.entrega-fallida}") String routingKeyEntregaFallida,
            @Value("${logistica.routing-keys.logistica-cambio-estado}") String routingKeyCambioEstado
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKeyInicioRuta = routingKeyInicioRuta;
        this.routingKeyEntregaExitosa = routingKeyEntregaExitosa;
        this.routingKeyEntregaFallida = routingKeyEntregaFallida;
        this.routingKeyCambioEstado = routingKeyCambioEstado;
    }

    public void publicarInicioRuta(InicioRutaEvent inicioRutaEvent) {
        try {
            rabbitTemplate.convertAndSend(exchange, routingKeyInicioRuta, inicioRutaEvent);
            log.info("Evento InicioRuta publicado con éxito.");
        } catch (AmqpException ex) {
            log.error("Error al publicar evento InicioRuta: {}", ex.getMessage(), ex);
        }
    }

    public void publicarCambioEstado(CambioEstadoDonacionEvent cambioEstadoDonacionEvent) {
        try {
            rabbitTemplate.convertAndSend(exchange, routingKeyCambioEstado, cambioEstadoDonacionEvent);
            log.info("Evento Cambio Estado publicado con éxito.");
        } catch (AmqpException ex) {
            log.error("Error al publicar evento EntregaExitosa: {}", ex.getMessage(), ex);
        }
    }

    public void publicarEntregaExitosa(EntregaExitosaEvent entregaExitosaEvent) {
        try {
            rabbitTemplate.convertAndSend(exchange, routingKeyEntregaExitosa, entregaExitosaEvent);
            log.info("Evento EntregaExitosa publicado con éxito.");
        } catch (AmqpException ex) {
            log.error("Error al publicar evento EntregaExitosa: {}", ex.getMessage(), ex);
        }
    }

    public void publicarEntregaFallida(EntregaFallidaEvent entregaFallidaEvent) {
        try {
            rabbitTemplate.convertAndSend(exchange, routingKeyEntregaFallida, entregaFallidaEvent);
            log.info("Evento EntregaFallida publicado con éxito.");
        } catch (AmqpException ex) {
            log.error("Error al publicar evento EntregaFallida: {}", ex.getMessage(), ex);
        }
    }
    public void publicarCambioConfirmado(CambioEstadoDonacionEvent evento) {
        publicarConfirmado(routingKeyCambioEstado, evento, evento.eventId().toString());
    }
    public void publicarInicioConfirmado(InicioRutaEvent evento) {
        publicarConfirmado(routingKeyInicioRuta, evento, evento.getEventId());
    }
    private void publicarConfirmado(String key, Object evento, String id) {
        var correlacion = new org.springframework.amqp.rabbit.connection.CorrelationData(java.util.UUID.randomUUID().toString());
        rabbitTemplate.convertAndSend(exchange, key, evento, message -> {
            message.getMessageProperties().setMessageId(id);
            message.getMessageProperties().setDeliveryMode(org.springframework.amqp.core.MessageDeliveryMode.PERSISTENT);
            return message;
        }, correlacion);
        try {
            var confirm = correlacion.getFuture().get(10, java.util.concurrent.TimeUnit.SECONDS);
            if (!confirm.ack() || correlacion.getReturned() != null)
                throw new IllegalStateException("RabbitMQ no confirmó la entrega a una cola");
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt(); throw new IllegalStateException("Publicación interrumpida", ex);
        } catch (java.util.concurrent.ExecutionException | java.util.concurrent.TimeoutException ex) {
            throw new IllegalStateException("Publicación pendiente de confirmación", ex);
        }
    }
}
