package ar.edu.utn.frba.ddsi.incentivos.events;

import ar.edu.utn.frba.ddsi.incentivos.dto.NotificationInsigniaRequest;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.CambioCategoriaDomainEvent;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.CumplimientoMisionDomainEvent;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.TipoMision;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.progresoCategoria.Colaborador;
import ar.edu.utn.frba.ddsi.incentivos.services.incentivos.IIncentivosService;
import ar.edu.utn.frba.ddsi.incentivos.services.n8n.N8nService;
import ar.edu.utn.frba.ddsi.incentivos.seeder.IncentivosSeeder;
import ar.edu.utn.frba.ddsi.incentivos.repositories.categorias.ICategoriasRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.subcategorias.ISubcategoriasRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.misiones.IMisionesRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.donante.IDonanteRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.donaciones.IRegistroDonacionesRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.analitica.IRankingMensualRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.event.TransactionalEventListenerFactory;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class N8nInsigniaListenerTest {
    private final N8nService n8n = mock(N8nService.class);
    private final IncentivosEventPublisher notificaciones = mock(IncentivosEventPublisher.class);
    private final TransaccionesSimuladas gestor = new TransaccionesSimuladas();
    private final TransactionTemplate transacciones = new TransactionTemplate(gestor);
    private AnnotationConfigApplicationContext contexto;

    @BeforeEach void configurarListeners() {
        // Sólo eventos Spring y transacciones simuladas: sin Boot, bases, RabbitMQ ni HTTP.
        contexto = new AnnotationConfigApplicationContext();
        contexto.registerBean(TransactionalEventListenerFactory.class);
        contexto.registerBean(N8nInsigniaListener.class, () -> new N8nInsigniaListener(n8n));
        contexto.registerBean(IncentivosEventListener.class, () ->
                new IncentivosEventListener(notificaciones, mock(IIncentivosService.class)));
        contexto.refresh();
    }

    @AfterEach void cerrar() { contexto.close(); }

    private Donante donante() {
        var donante = new Donante(1L, new Colaborador());
        donante.inicializarMisiones(List.of(new Mision(1L, "Hábil", TipoMision.HABIL_DONADOR,
                10, 1, "Nueva insignia", "Objetivo cumplido", "Colaborador")));
        return donante;
    }

    @Test void publicaUnaVezDespuesDelCommitAunqueLaMisionSeCompleteDosVecesYAscienda() {
        var donante = donante();
        var progreso = donante.obtenerProgresoMisionActual();
        doAnswer(invocacion -> { assertTrue(gestor.confirmada); return null; })
                .when(n8n).notificarNuevaInsignia(any());

        transacciones.executeWithoutResult(status -> {
            progreso.completar();
            progreso.completar();
            donante.obtenerYLimpiarEventos().forEach(contexto::publishEvent);
            verifyNoInteractions(n8n);
            verify(notificaciones).publicarCumplimientoMision(donante, "Hábil", progreso.getInsignia());
            verify(notificaciones).publicarCambioCategoria(donante, "Sostenedor");
        });
        var solicitud = ArgumentCaptor.forClass(NotificationInsigniaRequest.class);
        verify(n8n, times(1)).notificarNuevaInsignia(solicitud.capture());
        assertSame(progreso.getInsignia(), solicitud.getValue().getInsignia());
        assertTrue(donante.obtenerYLimpiarEventos().isEmpty());
    }

    @Test void noPublicaSiLaTransaccionRevierteONoExiste() {
        var donante = donante();
        donante.obtenerProgresoMisionActual().completar();
        var evento = donante.obtenerYLimpiarEventos().stream()
                .filter(CumplimientoMisionDomainEvent.class::isInstance).findFirst().orElseThrow();
        transacciones.executeWithoutResult(status -> {
            contexto.publishEvent(evento);
            status.setRollbackOnly();
        });
        contexto.publishEvent(evento);
        verifyNoInteractions(n8n);
        assertFalse(gestor.confirmada);
    }

    @Test void falloDeN8nNoPropagaErrorNiInterfiereConLasNotificaciones() {
        var donante = donante();
        var progreso = donante.obtenerProgresoMisionActual();
        doThrow(new IllegalStateException("n8n no disponible")).when(n8n).notificarNuevaInsignia(any());
        assertDoesNotThrow(() -> transacciones.executeWithoutResult(status -> {
            progreso.completar();
            donante.obtenerYLimpiarEventos().forEach(contexto::publishEvent);
        }));
        assertTrue(gestor.confirmada);
        assertTrue(progreso.isCompletada());
        verify(notificaciones).publicarCumplimientoMision(donante, "Hábil", progreso.getInsignia());
        verify(notificaciones).publicarCambioCategoria(donante, "Sostenedor");
        verify(n8n, times(1)).notificarNuevaInsignia(any());
    }

    @Test void categoriaIndependienteYEventoSinInsigniaNoGeneranPublicacion() {
        var donante = donante();
        transacciones.executeWithoutResult(status -> {
            contexto.publishEvent(new CambioCategoriaDomainEvent(donante, "Sostenedor"));
            contexto.publishEvent(new CumplimientoMisionDomainEvent(donante, "Evento anterior"));
        });
        verifyNoInteractions(n8n);
        verify(notificaciones).publicarCambioCategoria(donante, "Sostenedor");
        verify(notificaciones).publicarCumplimientoMision(donante, "Evento anterior", null);
    }

    @Test void seederConInsigniasHistoricasNoPublicaEnN8n() {
        var categorias = mock(ICategoriasRepository.class);
        var subcategorias = mock(ISubcategoriasRepository.class);
        var misiones = mock(IMisionesRepository.class);
        var donantes = mock(IDonanteRepository.class);
        var registros = mock(IRegistroDonacionesRepository.class);
        var rankings = mock(IRankingMensualRepository.class);
        when(categorias.save(any())).thenAnswer(i -> i.getArgument(0));
        when(subcategorias.save(any())).thenAnswer(i -> i.getArgument(0));
        when(donantes.save(any())).thenAnswer(i -> i.getArgument(0));
        when(registros.save(any())).thenAnswer(i -> i.getArgument(0));
        when(misiones.saveAll(any())).thenAnswer(i -> {
            List<Mision> catalogo = i.getArgument(0);
            for (int n = 0; n < catalogo.size(); n++) catalogo.get(n).setId((long) n + 1);
            return catalogo;
        });
        var reloj = java.time.Clock.fixed(java.time.Instant.parse("2026-12-09T12:00:00Z"), java.time.ZoneOffset.UTC);
        var seeder = new IncentivosSeeder(categorias, subcategorias, misiones, donantes, registros, rankings, reloj);
        transacciones.executeWithoutResult(status -> seeder.run());
        var guardados = ArgumentCaptor.forClass(Donante.class);
        verify(donantes, atLeastOnce()).save(guardados.capture());
        assertTrue(guardados.getAllValues().stream().flatMap(d -> d.getProgresosMisiones().stream())
                .anyMatch(p -> p.getInsignia() != null));
        guardados.getAllValues().forEach(d -> assertTrue(d.obtenerYLimpiarEventos().isEmpty()));
        verifyNoInteractions(n8n, notificaciones);
    }

    private static class TransaccionesSimuladas extends AbstractPlatformTransactionManager {
        private boolean confirmada;
        @Override protected Object doGetTransaction() { return new Object(); }
        @Override protected void doBegin(Object transaction, TransactionDefinition definition) { confirmada = false; }
        @Override protected void doCommit(DefaultTransactionStatus status) { confirmada = true; }
        @Override protected void doRollback(DefaultTransactionStatus status) { confirmada = false; }
    }
}
