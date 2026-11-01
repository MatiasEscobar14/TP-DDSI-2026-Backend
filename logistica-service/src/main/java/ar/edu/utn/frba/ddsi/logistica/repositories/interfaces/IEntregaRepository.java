package ar.edu.utn.frba.ddsi.logistica.repositories.interfaces;

import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IEntregaRepository extends MongoRepository<Entrega, String> {
    @Query("{ '_id': ?0 }")
    Optional<Entrega> findByMongoId(ObjectId id);
}