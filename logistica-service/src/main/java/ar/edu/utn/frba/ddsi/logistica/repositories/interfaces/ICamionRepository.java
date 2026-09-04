package ar.edu.utn.frba.ddsi.logistica.repositories.interfaces;

import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;

import java.util.List;
import java.util.Optional;

public interface ICamionRepository {
    Camion save(Camion camion);
    Optional<Camion> findById(Long id);
    List<Camion> findAll();
    void delete(Camion camion);
    boolean existsById(Long id);
    Optional<Camion> findByCodigo(String codigo);

}