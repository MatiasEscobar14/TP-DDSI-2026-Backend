package ar.edu.utn.frba.ddsi.incentivos.services.analitica;

import ar.edu.utn.frba.ddsi.incentivos.models.analitica.*;
import ar.edu.utn.frba.ddsi.incentivos.repositories.analitica.*;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.support.*;
import org.springframework.transaction.TransactionStatus;
import java.time.*;
import java.util.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class RankingServiceTest {
    private final IRankingMensualRepository repo = mock(IRankingMensualRepository.class);
    private final IActividadMensualRepository actividad = mock(IActividadMensualRepository.class);
    private final TransactionTemplate tx = mock(TransactionTemplate.class);
    private final Clock reloj = Clock.fixed(Instant.parse("2026-01-02T12:00:00Z"), ZoneOffset.UTC);
    private final RankingService service = new RankingService(repo, actividad, tx, reloj);
    private final Periodo diciembre = new Periodo(2025, 12);

    RankingServiceTest() {
        when(tx.execute(any())).thenAnswer(inv -> {
            TransactionCallback<?> operacion = inv.getArgument(0);
            return operacion.doInTransaction(mock(TransactionStatus.class));
        });
    }

    @Test void generaUnaVezYConsultaSnapshotSinRecalcular() {
        when(repo.findById(diciembre)).thenReturn(Optional.empty());
        when(actividad.actividadEntre(diciembre.inicio(), diciembre.finExclusivo()))
                .thenReturn(List.of(new ActividadMensualDonante(1L, "Juan", 3L)));
        when(repo.saveAndFlush(any())).thenAnswer(inv -> {
            RankingMensual r = inv.getArgument(0);
            when(repo.findById(diciembre)).thenReturn(Optional.of(r));
            return r;
        });
        var primero = service.generar(diciembre);
        assertEquals(primero, service.generar(diciembre));
        assertEquals(primero, service.consultar(diciembre));
        verify(repo).saveAndFlush(any());
        verify(actividad).actividadEntre(diciembre.inicio(), diciembre.finExclusivo());
        assertThrows(IllegalArgumentException.class, () -> service.generar(new Periodo(2026, 1)));
        assertThrows(IllegalArgumentException.class, () -> service.generar(new Periodo(2026, 2)));
    }

    @Test void carreraDeInsercionRetornaElRankingGanadorYJobCierraMesAnterior() {
        var ganador = RankingMensual.generar(diciembre, List.of(), LocalDateTime.now(reloj));
        when(repo.findById(diciembre)).thenReturn(Optional.empty(), Optional.of(ganador));
        when(actividad.actividadEntre(any(), any())).thenReturn(List.of());
        when(repo.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("PK duplicada"));
        assertEquals(2025, service.generar(diciembre).anio());
        verify(tx, times(2)).execute(any());
        RankingService delegado = mock(RankingService.class);
        new RankingMensualJob(delegado, reloj).generarMesAnterior();
        verify(delegado).generar(diciembre);
    }
}
