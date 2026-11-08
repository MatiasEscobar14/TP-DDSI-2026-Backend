package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.EventoProcesado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface IEventoProcesadoRepository extends JpaRepository<EventoProcesado, UUID> {
    boolean existsByEventId(UUID eventId);
}
