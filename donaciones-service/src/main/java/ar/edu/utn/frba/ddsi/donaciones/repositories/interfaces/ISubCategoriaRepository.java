package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.SubCategoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ISubCategoriaRepository extends JpaRepository<SubCategoria,Long> {
  /*SubCategoria save(SubCategoria subCategoria);
  Optional<SubCategoria> findById(Long id);
  List<SubCategoria> findAll();
  void delete(SubCategoria subCategoria);
  boolean existsById(Long id);
  boolean existsByNombre(String nombre);*/
}
