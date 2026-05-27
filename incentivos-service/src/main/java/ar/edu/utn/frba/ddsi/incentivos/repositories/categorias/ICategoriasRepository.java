package ar.edu.utn.frba.ddsi.incentivos.repositories.categorias;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Categoria;

import java.util.Optional;

public interface ICategoriasRepository {
    Optional<Categoria> getCategoriaById(Long id);
    void guardarCategoria(Categoria categoria);
}
