package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.SubCategoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ISubCategoriaRepository extends JpaRepository<SubCategoria,Long> {

  boolean existsByNombre(String nombre);

  Optional<SubCategoria> findByNombre(String nombre);

  List<SubCategoria> findByCategoriaId(Long categoriaId);
}
