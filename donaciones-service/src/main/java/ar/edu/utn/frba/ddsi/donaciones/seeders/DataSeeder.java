package ar.edu.utn.frba.ddsi.donaciones.seeders;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

  private final PersonaHumanaSeeder personaHumanaSeeder;
  private final PersonaJuridicaSeeder personaJuridicaSeeder;
  private final CategoriaSeeder categoriaSeeder;
  private final SubCategoriaSeeder subCategoriaSeeder;
  private final EntidadBeneficiariaSeeder entidadBeneficiariaSeeder;
  private final DonacionSeeder donacionSeeder;
  private final NecesidadSeeder necesidadSeeder;

  private final Flujo5Seeder flujo5Seeder;

  @Override
  public void run(String... args) {

    categoriaSeeder.seed();
    subCategoriaSeeder.seed();
    personaHumanaSeeder.seed();
    personaJuridicaSeeder.seed();
    entidadBeneficiariaSeeder.seed();
    donacionSeeder.seed();
    flujo5Seeder.seed();
    necesidadSeeder.seed();
  }
}