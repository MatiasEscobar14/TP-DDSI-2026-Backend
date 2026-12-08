package ar.edu.utn.frba.ddsi.incentivos.events;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.progresoCategoria.Colaborador;
import ar.edu.utn.frba.ddsi.incentivos.repositories.eventos.ILogrosPendientesRepository;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.CumplimientoMisionEvent;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class LogrosPendientesTest {
    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.EnumSource(LogroPendiente.Tipo.class)
    void publicaUsuarioDeAutenticacionYSoloRetiraTrasConfirmacion(LogroPendiente.Tipo tipo) {
        RabbitTemplate rabbit = mock(RabbitTemplate.class);
        var repo = mock(ILogrosPendientesRepository.class);
        var tx = mock(TransactionTemplate.class);
        var publisher = new IncentivosEventPublisher(rabbit, repo, tx, "eventos", "mision", "categoria");
        Donante d = new Donante(1L, new Colaborador());
        d.setUsuarioId(42L);
        String routingKey = tipo == LogroPendiente.Tipo.MISION ? "mision" : "categoria";
        Insignia insignia = new Insignia("Logro", "Descripción");
        LogroPendiente pendiente = new LogroPendiente(d, tipo, "Logro", insignia);
        when(repo.pendientes(any())).thenReturn(List.of(1L));
        when(repo.findByIdForUpdate(1L)).thenReturn(Optional.of(pendiente));
        doAnswer(inv -> {
            Consumer<TransactionStatus> accion = inv.getArgument(0);
            accion.accept(mock(TransactionStatus.class)); return null;
        }).when(tx).executeWithoutResult(any());
        doAnswer(inv -> {
            CorrelationData correlacion = inv.getArgument(3);
            correlacion.getFuture().complete(new CorrelationData.Confirm(false, "Broker no confirmó"));
            return null;
        }).doAnswer(inv -> {
            CorrelationData correlacion = inv.getArgument(3);
            correlacion.setReturned(new org.springframework.amqp.core.ReturnedMessage(
                    new org.springframework.amqp.core.Message(new byte[0]), 312, "NO_ROUTE", "eventos", "mision"));
            correlacion.getFuture().complete(new CorrelationData.Confirm(true, null));
            return null;
        }).doAnswer(inv -> {
            CorrelationData correlacion = inv.getArgument(3);
            correlacion.getFuture().complete(new CorrelationData.Confirm(true, null));
            return null;
        }).when(rabbit).convertAndSend(eq("eventos"), eq(routingKey), any(Object.class), any(CorrelationData.class));
        publisher.publicarPendientes();
        verify(repo, never()).delete(any());
        publisher.publicarPendientes();
        verify(repo, never()).delete(any());
        publisher.publicarPendientes();
        verify(repo).delete(pendiente);
        var evento = org.mockito.ArgumentCaptor.forClass(Object.class);
        verify(rabbit, times(3)).convertAndSend(eq("eventos"), eq(routingKey), evento.capture(), any(CorrelationData.class));
        var mapper = new tools.jackson.databind.ObjectMapper();
        for (Object publicado : evento.getAllValues()) {
            var json = mapper.readTree(mapper.writeValueAsString(publicado));
            assertEquals(42L, json.path("donante").path("usuarioId").asLong());
        }
        if (tipo == LogroPendiente.Tipo.MISION) {
            var cumplimiento = (CumplimientoMisionEvent) evento.getValue();
            assertEquals(1L, cumplimiento.getDonanteId());
            assertEquals("Logro", cumplimiento.getInsignia().nombre());
        } else {
            var cambio = (ar.edu.utn.frba.ddsi.incentivos.events.dto.CambioCategoriaEvent) evento.getValue();
            assertEquals(42L, cambio.getDonante().usuarioId());
        }
    }
}
