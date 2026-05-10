package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaHumana;

public interface IPersonaHumanaRepository {

  void save(PersonaHumana humana);
  boolean existsByDocumento(String nroDocumento);

}
