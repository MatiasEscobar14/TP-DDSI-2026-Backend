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

    @Value("${notificaciones.routing-keys.inicio-ruta}")
    private String routingKeyInicioRuta;

    @Value("${notificaciones.routing-keys.entrega-exitosa}")
    private String routingKeyEntregaExitosa;

    @Value("${notificaciones.routing-keys.entrega-fallida}")
    private String routingKeyEntregaFallida;

    @Value("${notificaciones.routing-keys.bienvenida-donante}")
    private String routingKeyBienvenidaDonante;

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

    @Value("${notificaciones.queues.inicio-ruta}")
    private String queueInicioRutaName;

    @Value("${notificaciones.queues.entrega-exitosa}")
    private String queueEntregaExitosaName;

    @Value("${notificaciones.queues.entrega-fallida}")
    private String queueEntregaFallidaName;

    @Value("${notificaciones.queues.bienvenida-donante}")
    private String queueBienvenidaDonanteName;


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
    public Queue queueInicioRuta() {
        return QueueBuilder.durable(queueInicioRutaName).build();
    }

    @Bean
    public Queue queueEntregaExitosa() {
        return QueueBuilder.durable(queueEntregaExitosaName).build();
    }

    @Bean
    public Queue queueEntregaFallida() {
        return QueueBuilder.durable(queueEntregaFallidaName).build();
    }

    @Bean
    public Queue queueBienvenidaDonante() {
        return QueueBuilder.durable(queueBienvenidaDonanteName).build();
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

    @Bean
    public Binding bindingInicioRuta(Queue queueInicioRuta, DirectExchange eventosExchange) {
        return BindingBuilder.bind(queueInicioRuta).to(eventosExchange).with(routingKeyInicioRuta);
    }

    @Bean
    public Binding bindingEntregaExitosa(Queue queueEntregaExitosa, DirectExchange eventosExchange) {
        return BindingBuilder.bind(queueEntregaExitosa).to(eventosExchange).with(routingKeyEntregaExitosa);
    }

    @Bean
    public Binding bindingEntregaFallida(Queue queueEntregaFallida, DirectExchange eventosExchange) {
        return BindingBuilder.bind(queueEntregaFallida).to(eventosExchange).with(routingKeyEntregaFallida);
    }

    @Bean
    public Binding bindingBienvenidaDonante(Queue queueBienvenidaDonante, DirectExchange eventosExchange) {
        return BindingBuilder.bind(queueBienvenidaDonante).to(eventosExchange).with(routingKeyBienvenidaDonante);
    }
}
