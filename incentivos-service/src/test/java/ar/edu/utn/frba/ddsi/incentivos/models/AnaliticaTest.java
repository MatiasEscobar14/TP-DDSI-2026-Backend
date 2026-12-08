package ar.edu.utn.frba.ddsi.incentivos.models;

import ar.edu.utn.frba.ddsi.incentivos.models.analitica.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.progresoCategoria.Colaborador;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.progreso.ProgresoDonacionesExitosas;
import org.junit.jupiter.api.Test;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class AnaliticaTest {
    @Test void periodosUsanLimitesExclusivosYRespetanCambioDeAnio() {
        Periodo enero = new Periodo(2026, 1);
        assertEquals(new Periodo(2025, 12), enero.anterior());
        assertTrue(enero.contiene(LocalDateTime.of(2026, 1, 1, 0, 0)));
        assertFalse(enero.contiene(LocalDateTime.of(2026, 2, 1, 0, 0)));
        assertThrows(IllegalArgumentException.class, () -> new Periodo(2026, 13));
        assertThrows(IllegalArgumentException.class, () -> enero.exigirCerrado(enero));
    }

    @Test void estadisticasSeparanDonacionesDeEntregasYEntidadesUnicas() {
        Donante d = new Donante(1L, new Colaborador());
        d.agregarDonacion(donacion(1, "2025-10-02T10:00:00", 7L, "2025-11-01T10:00:00"));
        d.agregarDonacion(donacion(2, "2025-12-31T10:00:00", 7L, "2026-01-01T10:00:00"));
        d.agregarDonacion(donacion(3, "2026-01-01T10:00:00", 8L, "2026-01-02T10:00:00"));
        d.agregarDonacion(donacion(4, "2026-01-03T10:00:00", 9L, null));
        var mision = new ProgresoDonacionesExitosas(); mision.setCompletada(true);
        d.getProgresosMisiones().add(mision);
        var e = EstadisticasDonante.calcular(d, new Periodo(2026, 1));
        assertEquals(4, e.totalDonacionesHistoricas());
        assertEquals(2, e.mensuales().donaciones());
        assertEquals(1, e.mensuales().donacionesAnteriores());
        assertEquals(1, e.mensuales().diferencia());
        assertEquals(100.0, e.mensuales().variacionPorcentual());
        assertEquals(0, e.donacionesPorMes().get("2025-11"));
        assertEquals(3, e.entregasExitosas());
        assertEquals(2, e.organizacionesAsistidas());
        assertEquals(1, e.misionesCompletadas());
        assertNull(new EstadisticasMensuales(new Periodo(2026, 1), 1, 0).variacionPorcentual());
        assertEquals(0.0, new EstadisticasMensuales(new Periodo(2026, 1), 0, 0).variacionPorcentual());
    }

    @Test void rankingDesempataPorIdConservaPosicionesFueraDelPodioYOmiteInactivos() {
        var r = RankingMensual.generar(new Periodo(2026, 1), List.of(
                new ActividadMensualDonante(4L, "Cuatro", 2L),
                new ActividadMensualDonante(2L, "Dos", 3L),
                new ActividadMensualDonante(5L, "Cinco", 0L),
                new ActividadMensualDonante(3L, "Tres", 1L),
                new ActividadMensualDonante(1L, "Uno", 3L)), LocalDateTime.now());
        assertEquals(List.of(1L, 2L, 4L), r.primerosTres().stream().map(PosicionRanking::getDonanteId).toList());
        assertEquals(4, r.posicionDe(3L));
        assertNull(r.posicionDe(5L));
        assertEquals(4, r.getPosiciones().size());
    }

    private Donacion donacion(long id, String creacion, Long entidad, String entrega) {
        Donacion d = new Donacion(id, null, LocalDateTime.parse(creacion));
        d.setEntidadBeneficiariaId(entidad);
        if (entrega != null) {
            d.setEntregadaExitosamente(true);
            d.setFechaEntrega(LocalDateTime.parse(entrega));
        }
        return d;
    }
}
