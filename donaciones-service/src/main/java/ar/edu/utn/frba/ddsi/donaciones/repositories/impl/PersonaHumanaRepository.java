package ar.edu.utn.frba.ddsi.donaciones.repositories.impl;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class PersonaHumanaRepository implements IPersonaHumanaRepository {

  private final List<PersonaHumana> personas = new ArrayList<>();
  private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

  @Override
  public PersonaHumana save(PersonaHumana persona) {
    if (persona.getId() == null) {
      persona.setId(generadorId.siguiente());
      personas.add(persona);
      return persona;
    }

    if (!existsById(persona.getId())) {
      throw new ResourceNotFoundException("Persona humana no encontrada");
    }

    personas.removeIf(d -> d.getId().equals(persona.getId()));
    personas.add(persona);
    return persona;
  }

  @Override
  public Optional<PersonaHumana> findById(Long id) {
    return personas.stream()
        .filter(p -> p.getId().equals(id))
        .findFirst();
  }

  @Override
  public List<PersonaHumana> findAll() {
    return new ArrayList<>(personas);
  }

  @Override
  public void delete(PersonaHumana persona) {
    if (!existsById(persona.getId())) {
      throw new ResourceNotFoundException("Persona humana no encontrada");
    }

    personas.removeIf(p -> p.getId().equals(persona.getId()));
  }

  @Override
  public boolean existsById(Long id) {
    return personas.stream()
        .anyMatch(d -> d.getId().equals(id));
  }

  @Override
  public Optional<PersonaHumana> findByNroDocumento(String nroDocumento) {
    return personas.stream()
        .filter(p -> p.getNroDocumento().equals(nroDocumento))
        .findFirst();
  }

  private boolean existsByDocumento(String nroDocumento) {
    return personas.stream()
        .anyMatch(p -> p.getNroDocumento().equals(nroDocumento));
  }

}
