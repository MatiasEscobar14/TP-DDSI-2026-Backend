package ar.edu.utn.frba.ddsi.incentivos.services.incentivos;

import ar.edu.utn.frba.ddsi.incentivos.client.donaciones.IDonacionesClient;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.input.RegistroDonacionInputDTO;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.CambioEstadoDonacionEvent;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.*;
import ar.edu.utn.frba.ddsi.incentivos.models.enums.TipoEventoProcesado;
import ar.edu.utn.frba.ddsi.incentivos.repositories.eventos.IEventosProcesadosRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.donaciones.IDonacionesRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.TransactionStatus;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.*;
import java.util.function.Consumer;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class CambiosEstadoDonacionTest {
    private final IEventosProcesadosRepository eventos = mock(IEventosProcesadosRepository.class);
    private final IDonacionesClient client = mock(IDonacionesClient.class);
    private final IDonacionesRepository donaciones = mock(IDonacionesRepository.class);
    private final TransactionTemplate transaction = mock(TransactionTemplate.class);
    private final IncentivosService servicio = new IncentivosService(null, null, null, mock(org.springframework.context.ApplicationEventPublisher.class),
            eventos, client, null, transaction, donaciones);

    @Test void eventoDuplicadoNoConsultaNiActualizaProgreso() {
        var evento = new CambioEstadoDonacionEvent(UUID.randomUUID(), 20L, null, "EN_DEPOSITO");
        when(eventos.existsByEventId(evento.eventId())).thenReturn(true);
        servicio.registrarCambioEstadoDonacion(evento);
        verifyNoInteractions(client, transaction);
    }

    @Test void falloDeIntegridadSinEventoPersistidoSePropaga() {
        var evento = new CambioEstadoDonacionEvent(UUID.randomUUID(), 20L, null, "EN_DEPOSITO");
        when(client.obtenerRegistroDonacionPorId(20L)).thenReturn(new RegistroDonacionInputDTO(20L, 1L, List.of()));
        var fallo = new DataIntegrityViolationException("fallo de persistencia");
        doThrow(fallo).when(transaction).executeWithoutResult(any());
        assertSame(fallo, assertThrows(DataIntegrityViolationException.class,
                () -> servicio.registrarCambioEstadoDonacion(evento)));
    }

    @Test void duplicadoConcurrenteConfirmadoNoSePropagaComoError() {
        var evento = new CambioEstadoDonacionEvent(UUID.randomUUID(), 20L, null, "EN_DEPOSITO");
        when(eventos.existsByEventId(evento.eventId())).thenReturn(false, true);
        when(client.obtenerRegistroDonacionPorId(20L)).thenReturn(new RegistroDonacionInputDTO(20L, 1L, List.of()));
        doThrow(new DataIntegrityViolationException("duplicado")).when(transaction).executeWithoutResult(any());
        assertDoesNotThrow(() -> servicio.registrarCambioEstadoDonacion(evento));
    }

    @Test void regresoAlDepositoSeIgnoraSinRegistrarOtraDonacion() {
        var evento = new CambioEstadoDonacionEvent(UUID.randomUUID(), null, 15L, "EN_DEPOSITO");
        servicio.registrarCambioEstadoDonacion(evento);
        var guardado = ArgumentCaptor.forClass(EventoProcesado.class);
        verify(eventos).save(guardado.capture());
        assertEquals(evento.eventId(), guardado.getValue().getEventId());
        assertEquals(TipoEventoProcesado.CAMBIO_ESTADO_DONACION_IGNORADO, guardado.getValue().getTipoEventoProcesado());
        verifyNoInteractions(client, donaciones);
    }

    @Test void depositoInicialSigueConsultandoElRegistroDeDonaciones() {
        when(client.obtenerRegistroDonacionPorId(20L)).thenReturn(new RegistroDonacionInputDTO(20L, 1L, List.of()));
        servicio.registrarCambioEstadoDonacion(new CambioEstadoDonacionEvent(UUID.randomUUID(), 20L, null, "EN_DEPOSITO"));
        verify(client).obtenerRegistroDonacionPorId(20L);
        verify(transaction).executeWithoutResult(any());
        verify(eventos, never()).save(any());
    }

    @Test void entregadaActualizaLaDonacionYProcesaSuMision() {
        Donacion donacion = new Donacion();
        donacion.setId(15L);
        Donante donante = mock(Donante.class);
        donacion.setDonante(donante);
        when(donaciones.findById(15L)).thenReturn(Optional.of(donacion));
        when(donante.obtenerYLimpiarEventos()).thenReturn(List.of());
        doAnswer(inv -> {
            Consumer<TransactionStatus> operacion = inv.getArgument(0);
            operacion.accept(mock(TransactionStatus.class));
            return null;
        }).when(transaction).executeWithoutResult(any());
        servicio.registrarCambioEstadoDonacion(new CambioEstadoDonacionEvent(UUID.randomUUID(), null, 15L, "ENTREGADA"));
        assertTrue(donacion.getEntregadaExitosamente());
        verify(donaciones).save(donacion);
        verify(donante).procesarDonacionEntregada(donacion);
        verifyNoInteractions(client);
    }
}
