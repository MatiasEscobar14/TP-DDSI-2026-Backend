package ar.edu.utn.frba.ddsi.donaciones.repositories.impl;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaJuridicaRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class PersonaJuridicaRepository implements IPersonaJuridicaRepository {

  private final List<PersonaJuridica> personas = new ArrayList<>();
  private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

  @Override
  public PersonaJuridica save(PersonaJuridica persona) {
    if (persona.getId() == null) {
      persona.setId(generadorId.siguiente());
      personas.add(persona);
      return persona;
    }

    if (!existsById(persona.getId())) {
      throw new ResourceNotFoundException("Persona jurídica no encontrada");
    }

    personas.removeIf(p -> p.getId().equals(persona.getId()));
    personas.add(persona);

    return persona;
  }

  @Override
  public Optional<PersonaJuridica> findById(Long id) {
    return personas.stream()
        .filter(p -> p.getId().equals(id))
        .findFirst();
  }

  @Override
  public List<PersonaJuridica> findAll() {
    return new ArrayList<>(personas);
  }

  @Override
  public void delete(PersonaJuridica persona) {
    if (!existsById(persona.getId())) {
      throw new ResourceNotFoundException("Persona jurídica no encontrada");
    }

    personas.removeIf(p -> p.getId().equals(persona.getId()));
  }

  @Override
  public boolean existsById(Long id) {
    return personas.stream()
        .anyMatch(p -> p.getId().equals(id));
  }

  @Override
  public Optional<PersonaJuridica> findByNroDocumento(String nroDocumento) {
    return personas.stream()
        .filter(p -> p.getNroDocumento().equals(nroDocumento))
        .findFirst();
  }

  private boolean existsByDocumento(String nroDocumento) {
    return personas.stream()
        .anyMatch(p -> p.getNroDocumento().equals(nroDocumento));
  }

}