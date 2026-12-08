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
    private final ar.edu.utn.frba.ddsi.incentivos.repositories.donante.IDonanteRepository donantes = mock(ar.edu.utn.frba.ddsi.incentivos.repositories.donante.IDonanteRepository.class);
    private final ar.edu.utn.frba.ddsi.incentivos.repositories.donaciones.IRegistroDonacionesRepository registros = mock(ar.edu.utn.frba.ddsi.incentivos.repositories.donaciones.IRegistroDonacionesRepository.class);
    private final IncentivosService servicio = new IncentivosService(donantes, registros, null, mock(org.springframework.context.ApplicationEventPublisher.class),
            eventos, client, null, transaction, donaciones, mock(ar.edu.utn.frba.ddsi.incentivos.repositories.misiones.IMisionesRepository.class), mock(ar.edu.utn.frba.ddsi.incentivos.services.analitica.RankingService.class));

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
        verifyNoInteractions(client, donaciones, eventos);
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
        when(donantes.findByIdForUpdate(1L)).thenReturn(Optional.of(donante));
        when(registros.existsById(20L)).thenReturn(true);
        when(client.obtenerRegistroDonacionPorId(20L)).thenReturn(new RegistroDonacionInputDTO(20L, 1L,
                List.of(new ar.edu.utn.frba.ddsi.incentivos.dto.donacion.input.DonacionInputDTO(15L, List.of(), 1L, java.time.LocalDateTime.now()))));
        when(donaciones.findById(15L)).thenReturn(Optional.of(donacion));
        when(donante.obtenerYLimpiarEventos()).thenReturn(List.of());
        doAnswer(inv -> {
            Consumer<TransactionStatus> operacion = inv.getArgument(0);
            operacion.accept(mock(TransactionStatus.class));
            return null;
        }).when(transaction).executeWithoutResult(any());
        var fecha = java.time.LocalDateTime.of(2026, 12, 1, 10, 0);
        for (int i = 0; i < 2; i++) servicio.registrarCambioEstadoDonacion(new CambioEstadoDonacionEvent(UUID.randomUUID(), 20L, 15L, "ENTREGADA", 7L, fecha, 5L, "DONACIONES", fecha));
        servicio.registrarCambioEstadoDonacion(new CambioEstadoDonacionEvent(UUID.randomUUID(), 20L, 15L, "EN_TRASLADO", 7L, null, 4L, "DONACIONES", fecha));
        assertEquals("ENTREGADA", donacion.getEstado());
        assertEquals(fecha, donacion.getFechaEntrega());
        assertEquals(7L, donacion.getEntidadBeneficiariaId());
        assertTrue(donacion.getEntregadaExitosamente());
        verify(donaciones, times(3)).save(donacion);
        verify(donante).procesarDonacionEntregada(donacion);
        verify(donante, never()).procesarRegistroDonacion(any());
    }
}
