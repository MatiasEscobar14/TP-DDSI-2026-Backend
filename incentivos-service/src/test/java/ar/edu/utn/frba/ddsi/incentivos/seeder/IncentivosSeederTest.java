package ar.edu.utn.frba.ddsi.incentivos.seeder;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import ar.edu.utn.frba.ddsi.incentivos.repositories.categorias.ICategoriasRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.donaciones.IRegistroDonacionesRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.donante.IDonanteRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.misiones.IMisionesRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.subcategorias.ISubcategoriasRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

class IncentivosSeederTest {
    private final ICategoriasRepository categorias = mock(ICategoriasRepository.class);
    private final ISubcategoriasRepository subcategorias = mock(ISubcategoriasRepository.class);
    private final IMisionesRepository misiones = mock(IMisionesRepository.class);
    private final IDonanteRepository donantes = mock(IDonanteRepository.class);
    private final IRegistroDonacionesRepository registros = mock(IRegistroDonacionesRepository.class);
    private final ar.edu.utn.frba.ddsi.incentivos.repositories.analitica.IRankingMensualRepository rankings =
            mock(ar.edu.utn.frba.ddsi.incentivos.repositories.analitica.IRankingMensualRepository.class);
    private final java.time.Clock reloj = java.time.Clock.systemDefaultZone();
    private final IncentivosSeeder seeder = new IncentivosSeeder(
            categorias, subcategorias, misiones, donantes, registros, rankings, reloj);

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 3, 4, 5})
    void noEscribeSiCualquieraDeLasTablasYaTieneDatos(int tabla) {
        List<JpaRepository<?, ?>> repositorios = List.of(donantes, categorias, subcategorias, misiones, registros, rankings);
        when(repositorios.get(tabla).count()).thenReturn(1L);
        seeder.run();
        verify(categorias, never()).save(any());
        verify(subcategorias, never()).save(any());
        verify(misiones, never()).saveAll(any());
        verify(donantes, never()).save(any());
        verify(registros, never()).save(any());
    }

    @Test
    void cargaBaseVaciaYOmitelaEnElSiguienteArranque() {
        when(categorias.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(subcategorias.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(donantes.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(misiones.saveAll(any())).thenAnswer(inv -> {
            List<Mision> catalogo = inv.getArgument(0);
            for (int i = 0; i < catalogo.size(); i++) catalogo.get(i).setId((long) i + 1);
            return catalogo;
        });
        when(registros.save(any())).thenAnswer(inv -> inv.getArgument(0));
        seeder.run();
        when(donantes.count()).thenReturn(2L);
        seeder.run();
        verify(categorias, times(2)).save(any());
        verify(subcategorias, times(4)).save(any());
        verify(misiones, times(1)).saveAll(any());
        verify(donantes, times(2)).save(any());
        verify(registros, times(10)).save(any());
        var captor = org.mockito.ArgumentCaptor.forClass(Donante.class);
        verify(donantes, times(2)).save(captor.capture());
        Donante juan = captor.getAllValues().getFirst();
        org.junit.jupiter.api.Assertions.assertEquals("Colaborador", juan.getProgresoCategoria().getNombreCategoria());
        org.junit.jupiter.api.Assertions.assertEquals(3, juan.getProgresosMisiones().stream().filter(p -> p.isCompletada()).count());
        org.junit.jupiter.api.Assertions.assertEquals(1, juan.obtenerProgresoMisionActual().getProgresoActual());
        Donante carlos = captor.getAllValues().getLast();
        org.junit.jupiter.api.Assertions.assertEquals(5, carlos.obtenerProgresoMisionActual().getProgresoActual());
        org.junit.jupiter.api.Assertions.assertEquals("Sostenedor", carlos.getProgresoCategoria().getNombreCategoria());
        org.junit.jupiter.api.Assertions.assertEquals(2L, juan.getUsuarioId());
        org.junit.jupiter.api.Assertions.assertEquals(3L, carlos.getUsuarioId());
        var historicos = org.mockito.ArgumentCaptor.forClass(ar.edu.utn.frba.ddsi.incentivos.models.analitica.RankingMensual.class);
        verify(rankings, times(3)).save(historicos.capture());
        org.junit.jupiter.api.Assertions.assertEquals(2L, historicos.getAllValues().getFirst().primerosTres().getFirst().getDonanteId());
        org.junit.jupiter.api.Assertions.assertEquals(1L, historicos.getAllValues().getLast().primerosTres().getFirst().getDonanteId());
        var periodoActual = ar.edu.utn.frba.ddsi.incentivos.models.analitica.Periodo.de(java.time.LocalDate.now(reloj));
        for (Donante d : List.of(juan, carlos)) {
            for (var progreso : d.getProgresosMisiones()) {
                if (!progreso.isCompletada()) continue;
                org.junit.jupiter.api.Assertions.assertFalse(periodoActual.contiene(progreso.getFechaCompletada()));
                org.junit.jupiter.api.Assertions.assertFalse(progreso.getFechaInicio().isAfter(progreso.getFechaCompletada()));
                org.junit.jupiter.api.Assertions.assertEquals(progreso.getFechaCompletada().toLocalDate(), progreso.getInsignia().getFechaOtorgamiento());
            }
        }
    }
}
