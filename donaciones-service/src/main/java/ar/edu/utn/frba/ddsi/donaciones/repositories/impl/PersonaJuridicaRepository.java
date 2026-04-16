package ar.edu.utn.frba.ddsi.donaciones.repositories.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaJuridicaRepository;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;

@Repository
public class PersonaJuridicaRepository implements IPersonaJuridicaRepository {

  private final List<PersonaJuridica> personas = new ArrayList<>();

  @Override
  public void save(PersonaJuridica persona) {
    if (existsByDocumento(persona.getNroDocumento())) {
      throw new RuntimeException("La persona ya existe");
    }
    personas.add(persona);
  }

  @Override
  public boolean existsByDocumento(String nroDocumento) {
    return personas.stream()
        .anyMatch(p -> p.getNroDocumento().equals(nroDocumento));
  }

}