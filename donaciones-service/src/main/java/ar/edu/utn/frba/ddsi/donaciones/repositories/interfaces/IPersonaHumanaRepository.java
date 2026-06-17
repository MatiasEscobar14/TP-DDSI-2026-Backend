package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaHumana;
import java.util.List;
import java.util.Optional;

public interface IPersonaHumanaRepository {

  PersonaHumana save(PersonaHumana humana);
  Optional<PersonaHumana> findById(Long id);
  List<PersonaHumana> findAll();
  void delete(PersonaHumana persona);
  boolean existsById(Long id);
  Optional<PersonaHumana> findByNroDocumento(String nroDocumento);
}
