package ar.edu.utn.frba.ddsi.incentivos.repositories.categorias;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Categoria;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class CategoriasRepository implements ICategoriasRepository {
    @Override
    public Optional<Categoria> getCategoriaById(Long id) {
        return null;
    }

    @Override
    public void guardarCategoria(Categoria categoria) {

    }
}
