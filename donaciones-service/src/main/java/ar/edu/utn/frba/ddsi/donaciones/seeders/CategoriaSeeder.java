package ar.edu.utn.frba.ddsi.donaciones.seeders;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.ICategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CategoriaSeeder {

  private final ICategoriaRepository repo;

  public void seed() {

    if (!repo.findAll().isEmpty()) return;

    Categoria c1 = new Categoria();
    c1.setNombre("Ropa");
    c1.setRequiereEstado(true);

    Categoria c2 = new Categoria();
    c2.setNombre("Alimentos");
    c2.setPerecedera(true);

    repo.save(c1);
    repo.save(c2);
  }
}