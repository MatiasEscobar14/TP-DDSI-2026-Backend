package ar.edu.utn.frba.ddsi.donaciones.seeders;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.ICategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CategoriaSeeder {

  public static final String ROPA = "Ropa";
  public static final String ALIMENTOS = "Alimentos";
  public static final String CONSERVAS = "Conservas";
  public static final String MUEBLES = "Muebles";

  private final ICategoriaRepository repo;

  public void seed() {
    guardarOActualizar(ROPA, true, false);
    guardarOActualizar(ALIMENTOS, false, false);
    guardarOActualizar(CONSERVAS, false, true);
    guardarOActualizar(MUEBLES, true, false);
  }

  private void guardarOActualizar(String nombre, boolean requiereEstado, boolean perecedera) {
    Categoria categoria = repo.findByNombre(nombre).orElseGet(Categoria::new);
    categoria.setNombre(nombre);
    categoria.setRequiereEstado(requiereEstado);
    categoria.setPerecedera(perecedera);
    repo.save(categoria);
  }
}
