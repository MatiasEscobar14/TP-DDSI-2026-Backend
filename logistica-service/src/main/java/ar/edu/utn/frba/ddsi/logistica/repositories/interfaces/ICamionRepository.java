package ar.edu.utn.frba.ddsi.logistica.repositories.interfaces;

import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ICamionRepository extends MongoRepository<Camion, String> {
    Optional<Camion> findByPatente(String patente);
    Optional<Camion> findByCodigo(String codigo);
}
