package ar.edu.utn.frba.ddsi.logistica.repositories.interfaces;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.EjecucionPlanificacion;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
public interface IEjecucionPlanificacionRepository extends MongoRepository<EjecucionPlanificacion, String> {
    List<EjecucionPlanificacion> findByEstadoOrderByCreadaAsc(String estado);
}
