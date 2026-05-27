package ar.edu.utn.frba.ddsi.donaciones.repositories.impl;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.ICategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class CategoriaRepository implements ICategoriaRepository {

  private final List<Categoria> categorias = new ArrayList<>();
  private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

  @Override
  public Categoria save(Categoria categoria) {
    if (categoria.getId() == null) {
      categoria.setId(generadorId.siguiente());
      categorias.add(categoria);
      return categoria;
    }

    if (!existsById(categoria.getId())) {
      throw new ResourceNotFoundException("Categoría no encontrada");
    }

    categorias.removeIf(d -> d.getId().equals(categoria.getId()));
    categorias.add(categoria);
    return categoria;

  }

  @Override
  public Optional<Categoria> findById(Long id) {
    return categorias.stream()
        .filter(d -> d.getId().equals(id))
        .findFirst();
  }

  @Override
  public List<Categoria> findAll() {
    return new ArrayList<>(categorias);
  }

  @Override
  public void delete(Categoria categoria) {
    if (!existsById(categoria.getId())) {
      throw new ResourceNotFoundException("Categoría no encontrada");
    }

    categorias.removeIf(d -> d.getId().equals(categoria.getId()));
  }

  @Override
  public boolean existsById(Long id) {
    return categorias.stream()
        .anyMatch(d -> d.getId().equals(id));
  }

  @Override
  public boolean existsByNombre(String nombre) {
    return categorias.stream()
        .anyMatch(d -> d.getNombre().equals(nombre));
  }
}
