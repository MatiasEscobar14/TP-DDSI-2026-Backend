package ar.edu.utn.frba.ddsi.donaciones.seeders;

import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {
    private final PersonaHumanaSeeder personaHumanaSeeder;
    private final PersonaJuridicaSeeder personaJuridicaSeeder;
    private final CategoriaSeeder categoriaSeeder;
    private final SubCategoriaSeeder subCategoriaSeeder;
    private final EntidadBeneficiariaSeeder entidadBeneficiariaSeeder;
    private final DonacionSeeder donacionSeeder;
    private final NecesidadSeeder necesidadSeeder;
    private final Flujo5Seeder flujo5Seeder;
    private final IDonacionRepository donaciones;
    private final IRegistroDonacionRepository registros;
    private final ICategoriaRepository categorias;
    private final ISubCategoriaRepository subcategorias;

    @Override
    @Transactional
    public void run(String... args) {
        // Las categorías son configuración (qué datos exige cada una): se actualizan en cada arranque
        // sin tocar datos, así un cambio llega también a las bases que ya tienen donaciones
        categoriaSeeder.seed();
        // La eliminación de datos se hace explícitamente antes de levantar toda la demo.
        // Nunca reinicializar un servicio que se recupera de una caída.
        if (donaciones.count() != 0 || registros.count() != 0) {
            log.info("Seeder Donaciones omitido: existen datos previos");
            return;
        }
        subCategoriaSeeder.seed();
        personaHumanaSeeder.seed();
        personaJuridicaSeeder.seed();
        entidadBeneficiariaSeeder.seed();

        var nombres = java.util.List.of("Ropa", "Alimentos", "Conservas", "Muebles");
        for (int i = 0; i < nombres.size(); i++) {
            long id = categorias.findByNombre(nombres.get(i)).orElseThrow().getId();
            if (id != i+1L) throw new IllegalStateException("ID de categoría inesperado: " + nombres.get(i));
        }
        var subs = java.util.List.of("Camisa","Pantalones","Arroz","Fideos","Lentejas","Latas de conserva","Sillas","Mesas");
        for (int i = 0; i < subs.size(); i++) {
            long id = subcategorias.findByNombre(subs.get(i)).orElseThrow().getId();
            if (id != i+1L) throw new IllegalStateException("ID de subcategoría inesperado: " + subs.get(i));
        }

        donacionSeeder.seed();
        flujo5Seeder.seed();
        necesidadSeeder.seed();
        log.info("Demo Donaciones: 22 donaciones y registros reales, F5 y F8 separados");
    }
}
