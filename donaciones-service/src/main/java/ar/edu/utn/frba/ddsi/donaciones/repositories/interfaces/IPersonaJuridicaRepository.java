package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaJuridica;

public interface IPersonaJuridicaRepository {

  void save(PersonaJuridica juridica);
  boolean existsByDocumento(String nroDocumento);

}
