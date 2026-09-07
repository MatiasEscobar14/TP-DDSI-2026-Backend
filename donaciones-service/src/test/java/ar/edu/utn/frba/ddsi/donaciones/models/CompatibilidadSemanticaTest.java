package ar.edu.utn.frba.ddsi.donaciones.models;


import ar.edu.utn.frba.ddsi.donaciones.config.MatchmakingProperties;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.*;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Algoritmos.CompatibilidadSemantica;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoNecesidad;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@ActiveProfiles("test")
public class CompatibilidadSemanticaTest {
    @Autowired
    private CompatibilidadSemantica algoritmo;
    @Autowired
    private MatchmakingProperties propiedades;

    @Test
    void testRankearDonacion_Semantica(){
        assertNotNull(propiedades.getPesos());
        System.out.println("Pesos cargados en el test: " + propiedades.getPesos().getA1());

        SubCategoria subCategoria = new SubCategoria();
        subCategoria.setNombre("Leche Larga Vida");

        Donacion donacion = new Donacion();
        donacion.setSubCategoria(subCategoria);

        Bien bienDonado = new Bien();

        bienDonado.setDescripcion("Leche entera");
        bienDonado.setCantidad(100);
        donacion.setBienes(List.of(bienDonado));

        Necesidad necesidadPerfecta = new Necesidad();
        necesidadPerfecta.setCompletada(false);
        necesidadPerfecta.setSubCategoria(subCategoria);
        necesidadPerfecta.setDescripcion("Leche entera");
        necesidadPerfecta.setCantidadRequerida(100);
        necesidadPerfecta.setTipoNecesidad(TipoNecesidad.EXTRAORDINARIA);

        Necesidad necesidadPeor = new Necesidad();
        necesidadPeor.setCompletada(false);
        necesidadPeor.setSubCategoria(subCategoria);
        necesidadPeor.setDescripcion("Alimento Vago");
        necesidadPeor.setCantidadRequerida(500);
        necesidadPeor.setTipoNecesidad(TipoNecesidad.RECURRENTE);

        EntidadBeneficiaria entidad = new EntidadBeneficiaria();
        entidad.setNecesidades(List.of(necesidadPeor,necesidadPerfecta));

        List<Necesidad> resultado = algoritmo.rankearDonacion(donacion,List.of(entidad));

        assertNotNull(resultado);
        assertEquals(2,resultado.size());
        assertEquals(necesidadPerfecta,resultado.getFirst(),"La primera deberia ser la necesidad perfecta por mayor puntaje");
        assertEquals(necesidadPeor,resultado.get(1), "La segunda deberia ser la de menor compatibilidad");
    }


}
