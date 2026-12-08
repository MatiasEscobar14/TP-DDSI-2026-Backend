package ar.edu.utn.frba.ddsi.incentivos.repositories.eventos;

import ar.edu.utn.frba.ddsi.incentivos.events.LogroPendiente;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public interface ILogrosPendientesRepository extends JpaRepository<LogroPendiente, Long> {
    @Query("select l.id from LogroPendiente l order by l.id")
    List<Long> pendientes(Pageable limite);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from LogroPendiente l where l.id = :id")
    Optional<LogroPendiente> findByIdForUpdate(@Param("id") Long id);
}
