package ar.edu.utn.frba.ddsi.logistica.repositories.interfaces;

import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IEntregaRepository extends MongoRepository<Entrega, String> {

}