package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.RegistroDonacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IRegistroDonacionRepository extends JpaRepository<RegistroDonacion,Long> {
}
