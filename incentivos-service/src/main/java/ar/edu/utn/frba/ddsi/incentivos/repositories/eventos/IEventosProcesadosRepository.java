package ar.edu.utn.frba.ddsi.incentivos.repositories.eventos;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.EventoProcesado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface IEventosProcesadosRepository
        extends JpaRepository<EventoProcesado, UUID> {
    boolean existsByEventId(UUID eventId);
}
