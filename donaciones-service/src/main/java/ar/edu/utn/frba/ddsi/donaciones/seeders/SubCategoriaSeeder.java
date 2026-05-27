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

  private final ISubCategoriaRepository repository;
  private final ICategoriaRepository categoriaRepository;

  public void seed() {

    if (!repository.findAll().isEmpty()) return;

    Categoria ropa = categoriaRepository.findAll()
        .stream()
        .filter(c -> c.getNombre().equals("Ropa"))
        .findFirst()
        .orElseThrow();

    Categoria alimentos = categoriaRepository.findAll()
        .stream()
        .filter(c -> c.getNombre().equals("Alimentos"))
        .findFirst()
        .orElseThrow();

    // SUBCATEGORÍAS ROPA
    SubCategoria camisas = new SubCategoria();
    camisas.setNombre("Camisa");
    camisas.setCategoria(ropa);

    SubCategoria pantalones = new SubCategoria();
    pantalones.setNombre("Pantalones");
    pantalones.setCategoria(ropa);

    // SUBCATEGORÍAS ALIMENTOS
    SubCategoria arroz = new SubCategoria();
    arroz.setNombre("Arroz");
    arroz.setCategoria(alimentos);

    SubCategoria fideos = new SubCategoria();
    fideos.setNombre("Fideos");
    fideos.setCategoria(alimentos);

    repository.save(camisas);
    repository.save(pantalones);
    repository.save(arroz);
    repository.save(fideos);
  }
}