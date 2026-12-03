package ar.edu.utn.frba.ddsi.incentivos.seeder;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.progreso.ProgresoMisionFactory;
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
    private final ProgresoMisionFactory factory = mock(ProgresoMisionFactory.class);
    private final IncentivosSeeder seeder = new IncentivosSeeder(
            categorias, subcategorias, misiones, donantes, registros, factory);

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 3, 4})
    void noEscribeSiCualquieraDeLasTablasYaTieneDatos(int tabla) {
        List<JpaRepository<?, ?>> repositorios = List.of(donantes, categorias, subcategorias, misiones, registros);
        when(repositorios.get(tabla).count()).thenReturn(1L);
        seeder.run();
        verify(categorias, never()).save(any());
        verify(subcategorias, never()).save(any());
        verify(misiones, never()).saveAll(any());
        verify(donantes, never()).save(any());
        verify(registros, never()).save(any());
        verifyNoInteractions(factory);
    }

    @Test
    void cargaBaseVaciaYOmitelaEnElSiguienteArranque() {
        when(categorias.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(subcategorias.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(donantes.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(misiones.findAll()).thenReturn(List.of());
        seeder.run();
        when(donantes.count()).thenReturn(2L);
        seeder.run();
        verify(categorias, times(2)).save(any());
        verify(subcategorias, times(4)).save(any());
        verify(misiones, times(1)).saveAll(any());
        verify(donantes, times(2)).save(any());
        verify(registros, times(2)).save(any());
    }
}
