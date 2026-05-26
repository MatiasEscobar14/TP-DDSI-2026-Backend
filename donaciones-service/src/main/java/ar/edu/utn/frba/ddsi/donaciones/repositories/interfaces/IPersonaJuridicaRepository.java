package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaJuridica;
import java.util.List;
import java.util.Optional;

public interface IPersonaJuridicaRepository {

  PersonaJuridica save(PersonaJuridica persona);
  Optional<PersonaJuridica> findById(Long id);
  List<PersonaJuridica> findAll();
  void delete(PersonaJuridica persona);
  boolean existsById(Long id);
  Optional<PersonaJuridica> findByNroDocumento(String nroDocumento);
}
