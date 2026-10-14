package ar.edu.utn.frba.ddsi.incentivos.repositories.categorias;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

public interface ICategoriasRepository extends JpaRepository<Categoria, Long> {
}
