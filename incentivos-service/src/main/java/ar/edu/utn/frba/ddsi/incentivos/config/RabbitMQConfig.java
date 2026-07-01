package ar.edu.utn.frba.ddsi.incentivos.config;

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
    public DirectExchange eventosExchange(@Value("${incentivos.exchange.eventos}") String name) {
        return new DirectExchange(name, true, false);
    }

    @Bean
    public Queue donacionRegistradaQueue(@Value("${incentivos.queues.donacion-registrada}") String name) {
        return new Queue(name, true);
    }

    @Bean
    public Binding donacionRegistradaBinding(Queue donacionRegistradaQueue, DirectExchange eventosExchange,
                                             @Value("${incentivos.routing-keys.donacion-registrada}") String routingKey) {
        return BindingBuilder
                .bind(donacionRegistradaQueue)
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
        return template;
    }
}
