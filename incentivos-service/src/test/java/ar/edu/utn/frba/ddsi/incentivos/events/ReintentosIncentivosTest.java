package ar.edu.utn.frba.ddsi.incentivos.events;

import ar.edu.utn.frba.ddsi.incentivos.config.ReintentosIncentivosConfig;
import org.aopalliance.intercept.MethodInvocation;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.ImmediateRequeueAmqpException;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.retry.MessageRecoverer;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReintentosIncentivosTest {
    @Test void errorPersistenteSeResguardaTrasTresIntentos() throws Throwable {
        var config = new ReintentosIncentivosConfig();
        MessageRecoverer recuperar = mock(MessageRecoverer.class);
        MethodInvocation invocacion = mock(MethodInvocation.class);
        Message mensaje = new Message("evento-original".getBytes());
        when(invocacion.getArguments()).thenReturn(new Object[] {null, mensaje});
        when(invocacion.proceed()).thenThrow(new IllegalStateException("persistencia"));
        config.reintentosIncentivos(recuperar).invoke(invocacion);
        verify(invocacion, times(3)).proceed();
        verify(recuperar).recover(eq(mensaje), any(Throwable.class));
        assertTrue(config.erroresIncentivosQueue("incentivos").isDurable());
        assertEquals("incentivos.errores", config.erroresIncentivosQueue("incentivos").getName());
    }

    @Test void conservaMensajeYReencolaSiNoSeConfirmaLaColaDeErrores() {
        var template = mock(RabbitTemplate.class);
        var recoverer = new ReintentosIncentivosConfig().recuperarMensajeIncentivos(template, "incentivos");
        Message mensaje = new Message("evento-original".getBytes());
        mensaje.getMessageProperties().setReceivedRoutingKey("origen");
        doAnswer(inv -> {
            CorrelationData cd = inv.getArgument(3);
            cd.getFuture().complete(new CorrelationData.Confirm(false, "falló"));
            return null;
        }).doAnswer(inv -> {
            CorrelationData cd = inv.getArgument(3);
            cd.getFuture().complete(new CorrelationData.Confirm(true, null));
            return null;
        }).when(template).send(eq(""), eq("incentivos.errores"), any(Message.class), any(CorrelationData.class));
        assertThrows(ImmediateRequeueAmqpException.class, () -> recoverer.recover(mensaje, new IllegalStateException("JPA")));
        assertDoesNotThrow(() -> recoverer.recover(mensaje, new IllegalStateException("JPA")));
        assertArrayEquals("evento-original".getBytes(), mensaje.getBody());
        assertEquals("origen", mensaje.getMessageProperties().getHeaders().get("x-original-routingKey"));
        assertEquals(MessageDeliveryMode.PERSISTENT, mensaje.getMessageProperties().getDeliveryMode());
    }
}
