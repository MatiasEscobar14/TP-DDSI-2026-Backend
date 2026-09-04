package ar.edu.utn.frba.ddsi.logistica.repositories.impl;

import ar.edu.utn.frba.ddsi.logistica.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Ruta;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IRutaRepository;
import ar.edu.utn.frba.ddsi.logistica.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class RutaRepository implements IRutaRepository {

  private final List<Ruta> rutas = new ArrayList<>();
  private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

  @Override
  public Ruta save(Ruta ruta) {

    if (ruta.getIdRuta() == null) {
      ruta.setIdRuta(generadorId.siguiente());
      rutas.add(ruta);
      return ruta;
    }

    if (!existsById(ruta.getIdRuta())) {
      throw new ResourceNotFoundException("Ruta no encontrada");
    }

    rutas.removeIf(r -> r.getIdRuta().equals(ruta.getIdRuta()));
    rutas.add(ruta);

    return ruta;
  }

  @Override
  public Optional<Ruta> findById(Long id) {
    return rutas.stream()
            .filter(r -> r.getIdRuta().equals(id))
            .findFirst();
  }

  @Override
  public List<Ruta> findAll() {
    return new ArrayList<>(rutas);
  }

  @Override
  public void delete(Ruta ruta) {

    if (!existsById(ruta.getIdRuta())) {
      throw new ResourceNotFoundException("Ruta no encontrada");
    }

    rutas.removeIf(r -> r.getIdRuta().equals(ruta.getIdRuta()));
  }

  @Override
  public boolean existsById(Long id) {
    return rutas.stream()
            .anyMatch(r -> r.getIdRuta().equals(id));
  }
}