package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Necesidad;
import java.util.List;
import java.util.Optional;

public interface INecesidadRepository {
  Necesidad save(Necesidad necesidad);
  Optional<Necesidad> findById(Long id);
  List<Necesidad> findAll();
  void delete(Necesidad necesidad);
  boolean existsById(Long id);
}
