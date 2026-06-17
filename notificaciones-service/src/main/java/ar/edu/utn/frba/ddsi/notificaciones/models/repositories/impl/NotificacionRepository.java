package ar.edu.utn.frba.ddsi.notificaciones.models.repositories.impl;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.INotificacionRepository;
import ar.edu.utn.frba.ddsi.notificaciones.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

@Repository
public class NotificacionRepository implements INotificacionRepository {

    private final List<Notificacion> notificaciones = new CopyOnWriteArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    @Override
    public List<Notificacion> findAll() {
        return new ArrayList<>(notificaciones);
    }

    @Override
    public Optional<Notificacion> findById(Long id) {
        return notificaciones.stream().filter(n -> n.getId().equals(id)).findFirst();
    }

    @Override
    public Notificacion save(Notificacion notificacion) {
        if (notificacion.getId() == null) {
            notificacion.setId(generadorId.siguiente());
            notificaciones.add(notificacion);
            return notificacion;
        }
        delete(notificacion);
        notificaciones.add(notificacion);
        return notificacion;
    }

    @Override
    public void delete(Notificacion notificacion) {
        if (notificacion.getId() == null) {
            return;
        }
        notificaciones.removeIf(n -> n.getId().equals(notificacion.getId()));
    }
}
