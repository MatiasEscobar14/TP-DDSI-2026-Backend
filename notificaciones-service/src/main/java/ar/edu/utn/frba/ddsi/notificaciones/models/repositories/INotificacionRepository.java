package ar.edu.utn.frba.ddsi.notificaciones.models.repositories;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;

import java.util.List;
import java.util.Optional;

public interface INotificacionRepository {
    List<Notificacion> findAll();

    Optional<Notificacion> findById(Long id);

    Notificacion save(Notificacion notificacion);

    void delete(Notificacion notificacion);
}
