package ar.edu.utn.frba.ddsi.donaciones.repositories.impl;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.*;

@Repository
public class DonacionRepository implements IDonacionRepository {

  private final List<Donacion> donaciones = new ArrayList<>();
  private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

  @Override
  public Donacion save(Donacion donacion) {

    if (donacion.getId() == null) {
      donacion.setId(generadorId.siguiente());
      donaciones.add(donacion);
      return donacion;
    }

    if (!existsById(donacion.getId())) {
      throw new ResourceNotFoundException("Donación no encontrada");
    }

    donaciones.removeIf(d -> d.getId().equals(donacion.getId()));
    donaciones.add(donacion);
    return donacion;
  }

  @Override
  public Optional<Donacion> findById(Long id) {
    return donaciones.stream()
        .filter(d -> d.getId().equals(id))
        .findFirst();
  }

  @Override
  public List<Donacion> findAll() {
    return new ArrayList<>(donaciones);
  }

  @Override
  public void delete(Donacion donacion) {
    if (!existsById(donacion.getId())) {
      throw new ResourceNotFoundException("Donación no encontrada");
    }

    donaciones.removeIf(d -> d.getId().equals(donacion.getId()));
  }

  @Override
  public boolean existsById(Long id) {
    return donaciones.stream()
        .anyMatch(d -> d.getId().equals(id));
  }

  //TODO: NECESARIO PARA RESOLVER ASIGNACIONES
  @Override
  public List<Donacion> findDonacionesPendientes() {
    return List.of();
  }
}
