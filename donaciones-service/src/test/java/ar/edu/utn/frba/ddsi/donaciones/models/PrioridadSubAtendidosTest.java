package ar.edu.utn.frba.ddsi.donaciones.models;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Algoritmos.PrioridadSubAtendidos;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.SubCategoria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockito.Mockito;


import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

public class PrioridadSubAtendidosTest {
    private PrioridadSubAtendidos algoritmo;
    private final Double alpha = 0.5;
    @BeforeEach
    void setUp(){
        algoritmo = new PrioridadSubAtendidos(alpha);
    }
    @Test
    void testRankearDonacionSubAtendidos(){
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
        when(ongOlvidada.cantidadDonacionesUltimoTrimestre()).thenReturn(0); // 👈 Recibió 0 donaciones!!
        when(ongOlvidada.getNecesidades()).thenReturn(List.of(necONGOlvidada));

        List <EntidadBeneficiaria> entidades = List.of(ongAtendida,ongOlvidada);
        List <Necesidad> resultado = algoritmo.rankearDonacion(donacionNueva,entidades);

        assertNotNull(resultado, "El resultado no debe ser nulo");

        assertFalse(resultado.isEmpty(),"Deberia retornar necesidades");
        assertEquals(necONGOlvidada,resultado.getFirst(), "La ong subatendida deberia ir primero al ranking");
    }
}


