package ar.edu.utn.frba.ddsi.notificaciones.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class RabbitMQConfig {

    @Value("${notificaciones.exchange.eventos}")
    private String eventosExchangeName;

    @Value("${notificaciones.routing-keys.inactividad-donante}")
    private String routingKeyInactividadDonante;

    @Value("${notificaciones.routing-keys.asignacion-entidad}")
    private String routingKeyAsignacionEntidad;

    @Value("${notificaciones.routing-keys.asignacion-donante}")
    private String routingKeyAsignacionDonante;

    @Value("${notificaciones.routing-keys.cumplimiento-mision}")
    private String routingKeyCumplimientoMision;

    @Value("${notificaciones.routing-keys.cambio-categoria}")
    private String routingKeyCambioCategoria;

    @Value("${notificaciones.queues.inactividad-donante}")
    private String queueInactividadDonanteName;

    @Value("${notificaciones.queues.asignacion-entidad}")
    private String queueAsignacionEntidadName;

    @Value("${notificaciones.queues.asignacion-donante}")
    private String queueAsignacionDonanteName;

    @Value("${notificaciones.queues.cumplimiento-mision}")
    private String queueCumplimientoMisionName;

    @Value("${notificaciones.queues.cambio-categoria}")
    private String queueCambioCategoriaName;

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public DirectExchange eventosExchange() {
        return new DirectExchange(eventosExchangeName, true, false);
    }

    @Bean
    public Queue queueInactividadDonante() {
        return QueueBuilder.durable(queueInactividadDonanteName).build();
    }

    @Bean
    public Queue queueAsignacionEntidad() {
        return QueueBuilder.durable(queueAsignacionEntidadName).build();
    }

    @Bean
    public Queue queueAsignacionDonante() {
        return QueueBuilder.durable(queueAsignacionDonanteName).build();
    }

    @Bean
    public Queue queueCumplimientoMision() {
        return QueueBuilder.durable(queueCumplimientoMisionName).build();
    }

    @Bean
    public Queue queueCambioCategoria() {
        return QueueBuilder.durable(queueCambioCategoriaName).build();
    }

    @Bean
    public Binding bindingInactividadDonante(Queue queueInactividadDonante, DirectExchange eventosExchange) {
        return BindingBuilder.bind(queueInactividadDonante).to(eventosExchange).with(routingKeyInactividadDonante);
    }

    @Bean
    public Binding bindingAsignacionEntidad(Queue queueAsignacionEntidad, DirectExchange eventosExchange) {
        return BindingBuilder.bind(queueAsignacionEntidad).to(eventosExchange).with(routingKeyAsignacionEntidad);
    }

    @Bean
    public Binding bindingAsignacionDonante(Queue queueAsignacionDonante, DirectExchange eventosExchange) {
        return BindingBuilder.bind(queueAsignacionDonante).to(eventosExchange).with(routingKeyAsignacionDonante);
    }

    @Bean
    public Binding bindingCumplimientoMision(Queue queueCumplimientoMision, DirectExchange eventosExchange) {
        return BindingBuilder.bind(queueCumplimientoMision).to(eventosExchange).with(routingKeyCumplimientoMision);
    }

    @Bean
    public Binding bindingCambioCategoria(Queue queueCambioCategoria, DirectExchange eventosExchange) {
        return BindingBuilder.bind(queueCambioCategoria).to(eventosExchange).with(routingKeyCambioCategoria);
    }
}
