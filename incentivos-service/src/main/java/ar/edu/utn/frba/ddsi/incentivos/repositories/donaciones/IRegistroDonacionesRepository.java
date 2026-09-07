package ar.edu.utn.frba.ddsi.incentivos.repositories.donaciones;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.RegistroDonacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IRegistroDonacionesRepository extends JpaRepository<RegistroDonacion, Long> {
}
