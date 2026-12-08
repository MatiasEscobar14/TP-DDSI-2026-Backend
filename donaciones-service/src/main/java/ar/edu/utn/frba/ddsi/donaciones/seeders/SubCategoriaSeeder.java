package ar.edu.utn.frba.ddsi.donaciones.seeders;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.SubCategoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.ICategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.ISubCategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SubCategoriaSeeder {

  public static final String CAMISA = "Camisa";
  public static final String PANTALONES = "Pantalones";
  public static final String ARROZ = "Arroz";
  public static final String FIDEOS = "Fideos";
  public static final String LENTEJAS = "Lentejas";
  public static final String LATAS_DE_CONSERVA = "Latas de conserva";
  public static final String SILLAS = "Sillas";
  public static final String MESAS = "Mesas";

  private final ISubCategoriaRepository repository;
  private final ICategoriaRepository categoriaRepository;

  public void seed() {
    guardarSiNoExiste(CAMISA, CategoriaSeeder.ROPA);
    guardarSiNoExiste(PANTALONES, CategoriaSeeder.ROPA);

    guardarSiNoExiste(ARROZ, CategoriaSeeder.ALIMENTOS);
    guardarSiNoExiste(FIDEOS, CategoriaSeeder.ALIMENTOS);
    guardarSiNoExiste(LENTEJAS, CategoriaSeeder.ALIMENTOS);

    guardarSiNoExiste(LATAS_DE_CONSERVA, CategoriaSeeder.CONSERVAS);

    guardarSiNoExiste(SILLAS, CategoriaSeeder.MUEBLES);
    guardarSiNoExiste(MESAS, CategoriaSeeder.MUEBLES);
  }

  private void guardarSiNoExiste(String nombre, String nombreCategoria) {
    if (repository.existsByNombre(nombre)) return;

    Categoria categoria = categoriaRepository.findByNombre(nombreCategoria).orElseThrow();

    SubCategoria subCategoria = new SubCategoria();
    subCategoria.setNombre(nombre);
    subCategoria.setCategoria(categoria);
    repository.save(subCategoria);
  }
}