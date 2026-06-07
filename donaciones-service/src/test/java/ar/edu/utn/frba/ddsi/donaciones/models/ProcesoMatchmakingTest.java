package ar.edu.utn.frba.ddsi.donaciones.models;


import ar.edu.utn.frba.ddsi.donaciones.models.entities.*;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Algoritmos.CompatibilidadSemantica;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Algoritmos.IAlgoritmo;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Algoritmos.PrioridadSubAtendidos;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Matchmaking.procesoMatchmaking;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IResultadoMatchmakingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

public class ProcesoMatchmakingTest {
    private procesoMatchmaking proceso;

    @BeforeEach
    void setUp() {
        double a1 = 0.4;
        double a2 = 0.4;
        double a3 = 0.2;

        IAlgoritmo semantico = new CompatibilidadSemantica(a1,a2,a3);
        double alpha = 0.5;
        IAlgoritmo subAtendidos = new PrioridadSubAtendidos(alpha);

        List<IAlgoritmo> algoritmos = List.of(semantico, subAtendidos);
        IResultadoMatchmakingRepository resultadoRepository = Mockito.mock(IResultadoMatchmakingRepository.class);

        proceso = new procesoMatchmaking(algoritmos, resultadoRepository);
    }

    @Test
    void testProcesar_donacion(){
        SubCategoria alimentos = new SubCategoria();
        alimentos.setNombre("Alimentos");

        Donacion donacion = new Donacion();
        donacion.setSubCategoria(alimentos);
        Bien bienDonado = new Bien();
        bienDonado.setDescripcion("Leche entera");
        bienDonado.setCantidad(100);
        donacion.setBienes(List.of(bienDonado));

        // 1. Necesidad Compartida (Entra en el top de ambos)
        Necesidad necesidadCompartida = new Necesidad();
        necesidadCompartida.setSubCategoria(alimentos);
        necesidadCompartida.setDescripcion("Leche entera");
        necesidadCompartida.setCompletada(false);
        necesidadCompartida.setCantidadRequerida(100);
        necesidadCompartida.setTipoNecesidad(TipoNecesidad.RECURRENTE);

        // 2. Necesidad a Filtrar (Sube en semántica, pero quedará afuera en subatendidos por el corte de 10)
        Necesidad necesidadSoloSemantica = new Necesidad();
        necesidadSoloSemantica.setSubCategoria(alimentos);
        necesidadSoloSemantica.setDescripcion("Leche descremada en polvo");
        necesidadSoloSemantica.setCompletada(false);
        necesidadSoloSemantica.setCantidadRequerida(100);
        necesidadSoloSemantica.setTipoNecesidad(TipoNecesidad.RECURRENTE);

        List<EntidadBeneficiaria> entidades = new ArrayList<>();

        // ONG Olvidada Alfa: 0 donaciones. Tiene la necesidad compartida. Va a quedar primera.
        EntidadBeneficiaria ongOlvidadaAlfa = Mockito.mock(EntidadBeneficiaria.class);
        when(ongOlvidadaAlfa.cantidadDonacionesUltimoTrimestre()).thenReturn(0);
        when(ongOlvidadaAlfa.getNecesidades()).thenReturn(new ArrayList<>(List.of(necesidadCompartida)));
        entidades.add(ongOlvidadaAlfa);

        // Creamos 10 ONGs prioritarias (0 donaciones) pero CADA UNA con una necesidad válida de "Alimentos".
        // Esto va a generar 10 elementos reales en el flatMap que van a llenar los cupos del Top 10.
        for (int i = 0; i < 10; i++) {
            Necesidad necesidadRelleno = new Necesidad();
            necesidadRelleno.setSubCategoria(alimentos);
            necesidadRelleno.setDescripcion("Relleno " + i);
            necesidadRelleno.setCompletada(false);
            necesidadRelleno.setCantidadRequerida(10);
            necesidadRelleno.setTipoNecesidad(TipoNecesidad.RECURRENTE);

            EntidadBeneficiaria ongRelleno = Mockito.mock(EntidadBeneficiaria.class);
            when(ongRelleno.cantidadDonacionesUltimoTrimestre()).thenReturn(0);
            when(ongRelleno.getNecesidades()).thenReturn(new ArrayList<>(List.of(necesidadRelleno)));
            entidades.add(ongRelleno);
        }

        // ONG Atendida: 99999 donaciones. Al final del ordenamiento. Sus necesidades quedarán en el puesto 12+.
        EntidadBeneficiaria ongAtendida = Mockito.mock(EntidadBeneficiaria.class);
        when(ongAtendida.cantidadDonacionesUltimoTrimestre()).thenReturn(99999);
        when(ongAtendida.getNecesidades()).thenReturn(new ArrayList<>(List.of(necesidadSoloSemantica)));
        entidades.add(ongAtendida);

        // Ejecución real
        List<Necesidad> resultado = proceso.procesarDonacion(donacion, entidades);

        // Validaciones
        assertNotNull(resultado);
        assertTrue(resultado.contains(necesidadCompartida), "Deberia incluir la necesidad compartida");
        assertFalse(resultado.contains(necesidadSoloSemantica), "Deberia incluir la semantica mediante la union");
        assertEquals(9, resultado.size(), "La union sin duplicados deberia dar 9 elementos totales");
    }
}
