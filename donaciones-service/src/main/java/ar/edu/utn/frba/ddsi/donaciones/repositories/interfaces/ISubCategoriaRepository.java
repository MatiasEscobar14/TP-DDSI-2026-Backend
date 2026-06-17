package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.SubCategoria;
import java.util.List;
import java.util.Optional;

public interface ISubCategoriaRepository {
  SubCategoria save(SubCategoria subCategoria);
  Optional<SubCategoria> findById(Long id);
  List<SubCategoria> findAll();
  void delete(SubCategoria subCategoria);
  boolean existsById(Long id);
  boolean existsByNombre(String nombre);
}
