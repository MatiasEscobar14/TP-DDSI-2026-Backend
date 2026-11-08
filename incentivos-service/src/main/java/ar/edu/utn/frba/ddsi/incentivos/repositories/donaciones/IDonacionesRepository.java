package ar.edu.utn.frba.ddsi.incentivos.repositories.donaciones;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IDonacionesRepository extends JpaRepository<Donacion, Long> {
}
