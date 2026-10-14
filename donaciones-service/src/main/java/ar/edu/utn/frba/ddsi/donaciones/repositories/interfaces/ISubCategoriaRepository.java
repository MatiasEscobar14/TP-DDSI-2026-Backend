package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.SubCategoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ISubCategoriaRepository extends JpaRepository<SubCategoria,Long> {

  boolean existsByNombre(String nombre);

  List<SubCategoria> findByCategoriaId(Long categoriaId);
}
