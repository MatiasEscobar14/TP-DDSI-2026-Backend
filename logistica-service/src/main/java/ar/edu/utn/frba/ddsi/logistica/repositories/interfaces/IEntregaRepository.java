package ar.edu.utn.frba.ddsi.logistica.repositories.interfaces;

import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public interface IEntregaRepository extends MongoRepository<Entrega, String> {
    @Query("{ '$or': [ { 'idDonacion': ?0 }, { 'donacion.idDonacion': ?0 } ] }")
    Optional<Entrega> findByIdDonacion(Long idDonacion);

}