package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.RegistroDonacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface IRegistroDonacionRepository extends JpaRepository<RegistroDonacion, Long> {
    @org.springframework.data.jpa.repository.Query("select r.id from RegistroDonacion r join r.donaciones d where d.id = :id")
    java.util.Optional<Long> findIdByDonacionId(@org.springframework.data.repository.query.Param("id") Long id);
}
