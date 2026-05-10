package ar.edu.utn.frba.ddsi.donaciones.repositories.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaHumanaRepository;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;

@Repository
public class PersonaHumanaRepository implements IPersonaHumanaRepository {

  private final List<PersonaHumana> personas = new ArrayList<>();

  @Override
  public void save(PersonaHumana persona) {
    if (existsByDocumento(persona.getNroDocumento())) {
      throw new RuntimeException("La persona ya existe");
    }
    personas.add(persona);
  }

  public boolean existsByDocumento(String nroDocumento) {
    return personas.stream()
        .anyMatch(p -> p.getNroDocumento().equals(nroDocumento));
  }

}
