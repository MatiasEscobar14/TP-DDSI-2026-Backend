package ar.edu.utn.frba.ddsi.logistica.repositories.interfaces;

import ar.edu.utn.frba.ddsi.logistica.models.entites.EventoProcesado;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface IEventoProcesadoRepository extends MongoRepository<EventoProcesado, String> {
    boolean existsByEventId(UUID eventId);
}
