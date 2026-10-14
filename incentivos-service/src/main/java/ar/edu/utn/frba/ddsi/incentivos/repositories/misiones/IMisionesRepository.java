package ar.edu.utn.frba.ddsi.incentivos.repositories.misiones;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IMisionesRepository extends JpaRepository<Mision, Long> {
}
