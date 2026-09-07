package ar.edu.utn.frba.ddsi.donaciones.models;

import ar.edu.utn.frba.ddsi.donaciones.config.MatchmakingProperties;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Algoritmos.PrioridadSubAtendidos;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.SubCategoria;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@SpringBootTest //Spring levanta el contexto y lee el application.properties
@ActiveProfiles("test")
public class PrioridadSubAtendidosTest {

    @Autowired // Spring te inyecta el algoritmo configurado de forma automática
    private PrioridadSubAtendidos algoritmo;

    @Autowired
    private MatchmakingProperties propiedades;

    @Test
    void testRankearDonacionSubAtendidos() {

        assertNotNull(propiedades.getSubatendidos());
        System.out.println("Alpha real del config en el test: " + propiedades.getSubatendidos().getAlpha());

        SubCategoria subCategoria = new SubCategoria();
        subCategoria.setNombre("Alimentos");

        Donacion donacionNueva = new Donacion();
        donacionNueva.setSubCategoria(subCategoria);

        Necesidad necONGAtendida = new Necesidad();
        necONGAtendida.setSubCategoria(subCategoria);
        necONGAtendida.setDescripcion("Arroz para comedor");
        necONGAtendida.setCompletada(false);

        EntidadBeneficiaria ongAtendida = Mockito.mock(EntidadBeneficiaria.class);
        when(ongAtendida.cantidadDonacionesUltimoTrimestre()).thenReturn(10);
        when(ongAtendida.getNecesidades()).thenReturn(List.of(necONGAtendida));

        Necesidad necONGOlvidada = new Necesidad();
        necONGOlvidada.setSubCategoria(subCategoria);
        necONGOlvidada.setDescripcion("Arroz urgente");
        necONGOlvidada.setCompletada(false);

        // Simulamos la Entidad Olvidada
        EntidadBeneficiaria ongOlvidada = Mockito.mock(EntidadBeneficiaria.class);
        when(ongOlvidada.cantidadDonacionesUltimoTrimestre()).thenReturn(0);
        when(ongOlvidada.getNecesidades()).thenReturn(List.of(necONGOlvidada));

        List<EntidadBeneficiaria> entidades = List.of(ongAtendida, ongOlvidada);

        List<Necesidad> resultado = algoritmo.rankearDonacion(donacionNueva, entidades);

        assertNotNull(resultado, "El resultado no debe ser nulo");
        assertFalse(resultado.isEmpty(), "Deberia retornar necesidades");
        assertEquals(necONGOlvidada, resultado.getFirst(), "La ong subatendida deberia ir primero al ranking");
    }
}
