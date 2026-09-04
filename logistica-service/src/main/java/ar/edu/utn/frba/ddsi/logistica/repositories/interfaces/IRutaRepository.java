package ar.edu.utn.frba.ddsi.logistica.repositories.interfaces;

import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Ruta;
import java.util.List;
import java.util.Optional;

public interface IRutaRepository {
    Ruta save(Ruta ruta);
    Optional<Ruta> findById(Long id);
    List<Ruta> findAll();
    void delete(Ruta ruta);
    boolean existsById(Long id);
}