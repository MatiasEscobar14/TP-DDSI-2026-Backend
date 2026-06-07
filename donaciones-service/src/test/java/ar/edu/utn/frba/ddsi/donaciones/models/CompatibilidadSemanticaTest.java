package ar.edu.utn.frba.ddsi.donaciones.models;


import ar.edu.utn.frba.ddsi.donaciones.models.entities.*;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Algoritmos.CompatibilidadSemantica;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoNecesidad;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;


public class CompatibilidadSemanticaTest {

    private CompatibilidadSemantica algoritmo;


    @BeforeEach
    void setUp() {

      double getA1 = 0.4;
      double getA2 = 0.4;
      double getA3 = 0.2;
      this.algoritmo = new CompatibilidadSemantica(getA1,getA2,getA3);

    }
    @Test
    void testRankearDonacion_Semantica(){
        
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
