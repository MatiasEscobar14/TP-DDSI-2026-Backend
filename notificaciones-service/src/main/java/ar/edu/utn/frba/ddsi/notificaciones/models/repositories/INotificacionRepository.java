package ar.edu.utn.frba.ddsi.notificaciones.models.repositories;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface INotificacionRepository extends JpaRepository<Notificacion, Long> {
    List<Notificacion> findAll();

    Optional<Notificacion> findById(Long id);

    Notificacion save(Notificacion notificacion);

    void delete(Notificacion notificacion);

    @Query("SELECT DISTINCT n FROM Notificacion n LEFT JOIN n.destinatario.contactos c " +
            "WHERE n.contactoDestino = :contacto OR c.contacto = :contacto")
    List<Notificacion> findByContacto(@Param("contacto") String contacto);
}
