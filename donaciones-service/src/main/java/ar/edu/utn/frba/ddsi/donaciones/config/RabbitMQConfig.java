package ar.edu.utn.frba.ddsi.donaciones.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public DirectExchange eventosExchange(@Value("${donaciones.exchange.eventos}") String name) {
        return new DirectExchange(name, true, false);
    }

    @Bean
    public Queue cambioEstadoDonacionQueue(@Value("${donaciones.queues.donacion-cambio-estado}") String name) {
        return new Queue(name, true);
    }

    @Bean
    public Binding cambioEstadoDonacionBinding(Queue cambioEstadoDonacionQueue, DirectExchange eventosExchange,
                                               @Value("${donaciones.routing-keys.logistica-cambio-estado}") String routingKey) {
        return BindingBuilder
                .bind(cambioEstadoDonacionQueue)
                .to(eventosExchange)
                .with(routingKey);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        template.setMandatory(true);
        return template;
    }
}
