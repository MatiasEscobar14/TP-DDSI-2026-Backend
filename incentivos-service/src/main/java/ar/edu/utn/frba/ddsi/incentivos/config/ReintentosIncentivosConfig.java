package ar.edu.utn.frba.ddsi.incentivos.config;

import org.aopalliance.intercept.MethodInterceptor;
import org.springframework.amqp.ImmediateRequeueAmqpException;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.config.RetryInterceptorBuilder;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory.ConfirmType;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.retry.MessageRecoverer;
import org.springframework.amqp.rabbit.retry.RepublishMessageRecovererWithConfirms;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;

@Configuration
public class ReintentosIncentivosConfig {
    @Bean
    public Queue erroresIncentivosQueue(@Value("${incentivos.queues.donacion-cambio-estado}") String cola) {
        // Cola adicional durable, sin consumidor automático ni TTL. No redeclarar la cola existente con nuevos argumentos.
        return new Queue(cola + ".errores", true);
    }

    @Bean
    public MessageRecoverer recuperarMensajeIncentivos(RabbitTemplate template,
            @Value("${incentivos.queues.donacion-cambio-estado}") String cola) {
        var recuperador = new RepublishMessageRecovererWithConfirms(template, "", cola + ".errores", ConfirmType.CORRELATED);
        recuperador.setConfirmTimeout(5000);
        return (mensaje, causa) -> {
            try {
                recuperador.recover(mensaje, causa);
            } catch (RuntimeException falloDePublicacion) {
                // Nunca confirmar el original si el broker no confirmó su resguardo.
                throw new ImmediateRequeueAmqpException("No se pudo resguardar el mensaje fallido", falloDePublicacion);
            }
        };
    }

    @Bean
    public MethodInterceptor reintentosIncentivos(MessageRecoverer recuperarMensajeIncentivos) {
        return RetryInterceptorBuilder.stateless().maxRetries(2)
                .backOffOptions(1000, 2, 5000).recoverer(recuperarMensajeIncentivos).build();
    }

    @Bean
    public SimpleRabbitListenerContainerFactory incentivosListenerContainerFactory(ConnectionFactory connectionFactory,
            MessageConverter messageConverter, MethodInterceptor reintentosIncentivos) {
        var factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter);
        factory.setAdviceChain(reintentosIncentivos);
        factory.setDefaultRequeueRejected(true);
        return factory;
    }
}
