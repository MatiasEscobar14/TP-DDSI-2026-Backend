package ar.edu.utn.frba.ddsi.donaciones.repositories.impl;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.SubCategoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.ISubCategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class SubCategoriaRepository implements ISubCategoriaRepository {

  private final List<SubCategoria> subCategorias = new ArrayList<>();
  private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

  @Override
  public SubCategoria save(SubCategoria subCategoria) {
    if (subCategoria.getId() == null) {
      subCategoria.setId(generadorId.siguiente());
      subCategorias.add(subCategoria);
      return subCategoria;
    }

    if (!existsById(subCategoria.getId())) {
      throw new ResourceNotFoundException("SubCategoría no encontrada");
    }

    subCategorias.removeIf(d -> d.getId().equals(subCategoria.getId()));
    subCategorias.add(subCategoria);
    return subCategoria;
  }

  @Override
  public Optional<SubCategoria> findById(Long id) {
    return subCategorias.stream()
        .filter(d -> d.getId().equals(id))
        .findFirst();
  }

  @Override
  public List<SubCategoria> findAll() {
    return new ArrayList<>(subCategorias);
  }

  @Override
  public void delete(SubCategoria subCategoria) {
    if (!existsById(subCategoria.getId())) {
      throw new ResourceNotFoundException("SubCategoría no encontrada");
    }

    subCategorias.removeIf(d -> d.getId().equals(subCategoria.getId()));
  }

  @Override
  public boolean existsById(Long id) {
    return subCategorias.stream()
        .anyMatch(d -> d.getId().equals(id));
  }

  @Override
  public boolean existsByNombre(String nombre) {
    return subCategorias.stream()
        .anyMatch(d -> d.getNombre().equals(nombre));
  }
}
