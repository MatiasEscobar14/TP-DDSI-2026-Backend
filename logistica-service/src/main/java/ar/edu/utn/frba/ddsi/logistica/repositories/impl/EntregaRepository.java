package ar.edu.utn.frba.ddsi.logistica.repositories.impl;

import ar.edu.utn.frba.ddsi.logistica.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IEntregaRepository;
import ar.edu.utn.frba.ddsi.logistica.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class EntregaRepository implements IEntregaRepository {
  private final List<Entrega> entregas = new ArrayList<>();

  private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

  @Override
  public Entrega save(Entrega entrega) {

    if (entrega.getIdEntrega() == null) {
      entrega.setIdEntrega(generadorId.siguiente());
      entregas.add(entrega);
      return entrega;
    }

    if (!existsById(entrega.getIdEntrega())) {
      throw new ResourceNotFoundException("Entrega no encontrada");
    }

    entregas.removeIf(e -> e.getIdEntrega().equals(entrega.getIdEntrega()));

    entregas.add(entrega);

    return entrega;
  }

  @Override
  public Optional<Entrega> findById(Long id) {

    return entregas.stream()
            .filter(e -> e.getIdEntrega().equals(id))
            .findFirst();
  }

  @Override
  public List<Entrega> findAll() {
    return new ArrayList<>(entregas);
  }

  @Override
  public void delete(Entrega entrega) {

    if (!existsById(entrega.getIdEntrega())) {
      throw new ResourceNotFoundException("Entrega no encontrada");
    }

    entregas.removeIf(e -> e.getIdEntrega().equals(entrega.getIdEntrega()));
  }

  @Override
  public boolean existsById(Long id) {
    return entregas.stream()
            .anyMatch(e -> e.getIdEntrega().equals(id));
  }

  @Override
  public List<Entrega> saveAll(List<Entrega> entregas) {
    return entregas.stream()
            .map(this::save)
            .toList();
  }
}