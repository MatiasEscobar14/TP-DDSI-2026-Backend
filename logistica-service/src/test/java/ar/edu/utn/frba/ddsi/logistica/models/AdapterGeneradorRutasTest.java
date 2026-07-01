package ar.edu.utn.frba.ddsi.logistica.models;

import ar.edu.utn.frba.ddsi.logistica.dtos.output.RutaExternaDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entites.adapters.AdaptadoGenerador;
import ar.edu.utn.frba.ddsi.logistica.models.entites.adapters.AdapterGeneradorRutas;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.verify;


@ExtendWith(MockitoExtension.class)
class AdapterGeneradorRutasTest {

    @Mock
    private AdaptadoGenerador adaptadoGeneradorMock;

    @InjectMocks
    private AdapterGeneradorRutas adapter;

    @Test
    void testPlanificarLlamaAlAdaptadoCorrectamente() {
        Donacion donacion = mock(Donacion.class);
        Camion camion = mock(Camion.class);

        List<Donacion> donaciones = Collections.singletonList(donacion);
        List<Camion> camiones = Collections.singletonList(camion);

        // Asegúrate de que RutaExternaDTO acepte estos dos argumentos
        when(adaptadoGeneradorMock.generarRuta(anyList(), anyList()))
                .thenReturn(Collections.singletonList(new RutaExternaDTO(1L, Collections.emptyList())));

        adapter.planificar(donaciones, camiones);

        verify(adaptadoGeneradorMock, times(1)).generarRuta(anyList(), anyList());
    }
}