package ar.edu.utn.frba.ddsi.donaciones.repositories.impl;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.INecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class NecesidadRepository implements INecesidadRepository {

  private final List<Necesidad> necesidades = new ArrayList<>();
  private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();


  @Override
  public Necesidad save(Necesidad necesidad) {
    if(necesidad.getId() == null) {

      necesidad.setId(generadorId.siguiente());
      necesidades.add(necesidad);

      return necesidad;
    }

    if(!existsById(necesidad.getId())) {
      throw new ResourceNotFoundException("Necesidad no encontrada");
    }

    necesidades.removeIf(n -> n.getId().equals(necesidad.getId()));
    necesidades.add(necesidad);
    return necesidad;
  }

  @Override
  public Optional<Necesidad> findById(Long id) {
    return necesidades.stream()
        .filter(n -> n.getId().equals(id))
        .findFirst();
  }

  @Override
  public List<Necesidad> findAll() {
    return new ArrayList<>(necesidades);
  }

  @Override
  public void delete(Necesidad necesidad) {
    if(!existsById(necesidad.getId())) {
      throw new ResourceNotFoundException("Necesidad no encontrada");
    }

    necesidades.removeIf(n -> n.getId().equals(necesidad.getId()));
  }

  @Override
  public boolean existsById(Long id) {
    return necesidades.stream()
        .anyMatch(n -> n.getId().equals(id));
  }
}
