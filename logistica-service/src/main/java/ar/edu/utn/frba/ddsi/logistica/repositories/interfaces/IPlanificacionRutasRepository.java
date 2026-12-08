package ar.edu.utn.frba.ddsi.logistica.repositories.interfaces;

import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.PlanificacionRutas;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IPlanificacionRutasRepository extends MongoRepository<PlanificacionRutas, String> {
    java.util.List<PlanificacionRutas> findByEjecucionId(String ejecucionId);
}
