package ar.edu.utn.frba.ddsi.logistica.repositories.interfaces;

import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import java.util.List;
import java.util.Optional;

public interface IEntregaRepository {
  Entrega save(Entrega entrega);
  Optional<Entrega> findById(Long id);
  List<Entrega> findAll();
  void delete(Entrega entrega);
  boolean existsById(Long id);
  List<Entrega> saveAll(List<Entrega> entregas);
}
