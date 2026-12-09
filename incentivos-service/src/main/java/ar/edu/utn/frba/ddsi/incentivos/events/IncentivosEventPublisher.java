package ar.edu.utn.frba.ddsi.incentivos.events;

import ar.edu.utn.frba.ddsi.incentivos.events.dto.CambioCategoriaEvent;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.ContactoEvent;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.CumplimientoMisionEvent;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.DonanteEvent;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class IncentivosEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(IncentivosEventPublisher.class);

    private final ar.edu.utn.frba.ddsi.incentivos.repositories.eventos.ILogrosPendientesRepository pendientes;
    private final org.springframework.transaction.support.TransactionTemplate transacciones;
    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKeyCumplimientoMision;
    private final String routingKeyCambioCategoria;

    public IncentivosEventPublisher(
            RabbitTemplate rabbitTemplate,
            ar.edu.utn.frba.ddsi.incentivos.repositories.eventos.ILogrosPendientesRepository pendientes,
            org.springframework.transaction.support.TransactionTemplate transacciones,
            @Value("${incentivos.exchange.eventos}") String exchange,
            @Value("${incentivos.routing-keys.cumplimiento-mision}") String routingKeyCumplimientoMision,
            @Value("${incentivos.routing-keys.cambio-categoria}") String routingKeyCambioCategoria
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.pendientes = pendientes;
        this.transacciones = transacciones;
        this.exchange = exchange;
        this.routingKeyCumplimientoMision = routingKeyCumplimientoMision;
        this.routingKeyCambioCategoria = routingKeyCambioCategoria;
    }

    // El listener guarda estos eventos en la misma transacción que el progreso.
    @org.springframework.transaction.annotation.Transactional(propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
    public void publicarCumplimientoMision(Donante donante, String mision) {
        publicarCumplimientoMision(donante, mision, null);
    }

    @org.springframework.transaction.annotation.Transactional(propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
    public void publicarCumplimientoMision(Donante donante, String mision,
            ar.edu.utn.frba.ddsi.incentivos.models.entities.Insignia insignia) {
        pendientes.save(new LogroPendiente(donante, LogroPendiente.Tipo.MISION, mision, insignia));
    }

    @org.springframework.transaction.annotation.Transactional(propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
    public void publicarCambioCategoria(Donante donante, String categoria) {
        pendientes.save(new LogroPendiente(donante, LogroPendiente.Tipo.CATEGORIA, categoria));
    }

    @org.springframework.scheduling.annotation.Scheduled(fixedDelayString = "${incentivos.eventos.intervalo-ms:1000}")
    public void publicarPendientes() {
        for (Long id : pendientes.pendientes(org.springframework.data.domain.PageRequest.of(0, 50))) {
            try {
                transacciones.executeWithoutResult(status -> pendientes.findByIdForUpdate(id).ifPresent(logro -> {
                    DonanteEvent donante = mapearADonanteEvent(logro.getDonante());
                    Object evento = logro.getTipo() == LogroPendiente.Tipo.MISION
                            ? new CumplimientoMisionEvent(donante, logro.getDetalle(), logro.getDonante().getId(),
                                logro.getInsignia() == null ? null : new ar.edu.utn.frba.ddsi.incentivos.dto.insignias.InsigniasResponse(
                                    logro.getInsignia().getNombre(), logro.getInsignia().getDescripcion(),
                                    logro.getInsignia().getFechaOtorgamiento()))
                            : new CambioCategoriaEvent(donante, logro.getDetalle());
                    String routingKey = logro.getTipo() == LogroPendiente.Tipo.MISION
                            ? routingKeyCumplimientoMision : routingKeyCambioCategoria;
                    enviarConfirmado(id, routingKey, evento);
                    pendientes.delete(logro);
                }));
            } catch (RuntimeException ex) {
                log.warn("Logro {} pendiente de reintento: {}", id, ex.getMessage());
                break;
            }
        }
    }

    private void enviarConfirmado(Long id, String routingKey, Object evento) {
        var correlacion = new org.springframework.amqp.rabbit.connection.CorrelationData("incentivos-logro-" + id);
        rabbitTemplate.convertAndSend(exchange, routingKey, evento, correlacion);
        try {
            var confirmacion = correlacion.getFuture().get(5, java.util.concurrent.TimeUnit.SECONDS);
            if (!confirmacion.isAck() || correlacion.getReturned() != null) {
                throw new org.springframework.amqp.AmqpException("Publicación rechazada o sin cola de destino");
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new org.springframework.amqp.AmqpException("Publicación interrumpida", ex);
        } catch (java.util.concurrent.ExecutionException | java.util.concurrent.TimeoutException ex) {
            throw new org.springframework.amqp.AmqpException("Publicación sin confirmación", ex);
        }
    }

    private DonanteEvent mapearADonanteEvent(Donante donante) {
        List<ContactoEvent> contactos = donante.getContactos().stream()
                .map(c -> new ContactoEvent(c.getTipoContacto().toString(), c.getDetalle(), c.getEsPredeterminado()))
                .collect(Collectors.toList());
        return new DonanteEvent(donante.getNombre(), contactos, donante.getUsuarioId());
    }
}
