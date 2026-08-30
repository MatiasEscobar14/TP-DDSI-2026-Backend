package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ICategoriaRepository extends JpaRepository<Categoria,Long> {
  /*Categoria save(Categoria categoria);
  Optional<Categoria> findById(Long id);
  List<Categoria> findAll();
  void delete(Categoria categoria);
  boolean existsById(Long id);
  boolean existsByNombre(String nombre);*/
}
