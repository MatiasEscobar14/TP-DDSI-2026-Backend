package ar.edu.utn.frba.ddsi.donaciones.models;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SeparadorDeDonacionesTest {

    private SeparadorDonacion separadorDonacion;

    @BeforeEach
    void setUp() {
        separadorDonacion = new SeparadorDonacion();
    }

    @Test
    void separarLasDonacionesPorSubcategoria() {

        SubCategoria subCategoriaA = new SubCategoria();
        subCategoriaA.setNombre("Alimentos");

        SubCategoria subCategoriaB = new SubCategoria();
        subCategoriaB.setNombre("Mobiliario");

        Bien bien1 = new Bien();
        bien1.setSubCategoria(subCategoriaA);

        Bien bien2 = new Bien();
        bien2.setSubCategoria(subCategoriaA);

        Bien bien3 = new Bien();
        bien3.setSubCategoria(subCategoriaB);

        RegistroDonacion registro =
                new RegistroDonacion("Donación de prueba");

        registro.setBienes(List.of(
                bien1,
                bien2,
                bien3
        ));

        List<Donacion> donaciones =
                separadorDonacion.separar(registro);

        assertEquals(2, donaciones.size());

        Donacion donacionAlimentos = donaciones.stream()
                .filter(d -> d.getSubCategoria().equals(subCategoriaA))
                .findFirst()
                .orElseThrow();

        assertEquals(2, donacionAlimentos.getBienes().size());

        Donacion donacionMobiliario = donaciones.stream()
                .filter(d -> d.getSubCategoria().equals(subCategoriaB))
                .findFirst()
                .orElseThrow();

        assertEquals(1, donacionMobiliario.getBienes().size());
    }

    @Test
    void separarBienesDeLaMismaSubcategoriaPorFechaDeVencimiento() {

        SubCategoria subCategoria = new SubCategoria();
        subCategoria.setNombre("Fideos");

        Bien bien1 = new Bien();
        bien1.setSubCategoria(subCategoria);
        bien1.setFechaVencimiento(
                LocalDate.of(2027, 1, 1)
        );

        Bien bien2 = new Bien();
        bien2.setSubCategoria(subCategoria);
        bien2.setFechaVencimiento(
                LocalDate.of(2027, 1, 1)
        );

        Bien bien3 = new Bien();
        bien3.setSubCategoria(subCategoria);
        bien3.setFechaVencimiento(
                LocalDate.of(2027, 6, 1)
        );

        RegistroDonacion registro =
                new RegistroDonacion("Donación de alimentos");

        registro.setBienes(List.of(
                bien1,
                bien2,
                bien3
        ));

        List<Donacion> donaciones =
                separadorDonacion.separar(registro);

        assertEquals(2, donaciones.size());

        assertTrue(
                donaciones.stream()
                        .anyMatch(d ->
                                d.getBienes().size() == 2
                        )
        );

        assertTrue(
                donaciones.stream()
                        .anyMatch(d ->
                                d.getBienes().size() == 1
                        )
        );
    }

    @Test
    void separarPrimeroPorSubcategoriaYLuegoPorVencimiento() {

        SubCategoria alimentos = new SubCategoria();
        alimentos.setNombre("Alimentos");

        SubCategoria mobiliario = new SubCategoria();
        mobiliario.setNombre("Mobiliario");

        Bien fideos1 = new Bien();
        fideos1.setSubCategoria(alimentos);
        fideos1.setFechaVencimiento(
                LocalDate.of(2027, 1, 1)
        );

        Bien fideos2 = new Bien();
        fideos2.setSubCategoria(alimentos);
        fideos2.setFechaVencimiento(
                LocalDate.of(2027, 1, 1)
        );

        Bien fideos3 = new Bien();
        fideos3.setSubCategoria(alimentos);
        fideos3.setFechaVencimiento(
                LocalDate.of(2027, 6, 1)
        );

        Bien silla = new Bien();
        silla.setSubCategoria(mobiliario);

        Bien mesa = new Bien();
        mesa.setSubCategoria(mobiliario);

        RegistroDonacion registro =
                new RegistroDonacion("Donación mixta");

        registro.setBienes(List.of(
                fideos1,
                fideos2,
                fideos3,
                silla,
                mesa
        ));

        List<Donacion> donaciones =
                separadorDonacion.separar(registro);

        assertEquals(3, donaciones.size());

        Donacion donacionMobiliario =
                donaciones.stream()
                        .filter(d ->
                                d.getSubCategoria().equals(mobiliario)
                        )
                        .findFirst()
                        .orElseThrow();

        assertEquals(2, donacionMobiliario.getBienes().size());

        List<Donacion> donacionesAlimentos =
                donaciones.stream()
                        .filter(d ->
                                d.getSubCategoria().equals(alimentos)
                        )
                        .toList();

        assertEquals(2, donacionesAlimentos.size());
    }
}
