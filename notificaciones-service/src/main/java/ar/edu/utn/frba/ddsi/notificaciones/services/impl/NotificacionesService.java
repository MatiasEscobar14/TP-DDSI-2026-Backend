package ar.edu.utn.frba.ddsi.notificaciones.services.impl;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.INotificacionRepository;
import ar.edu.utn.frba.ddsi.notificaciones.services.INotificacionesService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificacionesService implements INotificacionesService {

    private final INotificacionRepository notificacionRepository;

    public NotificacionesService(INotificacionRepository notificacionRepository) {
        this.notificacionRepository = notificacionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Notificacion> obtenerNotificacionesPorUsuario(String contacto) {
        return this.notificacionRepository.findByContacto(contacto);
    }

    @Override
    @Transactional(readOnly = true)
    public Notificacion obtenerPorID(Long id) {
        return this.notificacionRepository.findById(id).orElse(null);
    }
}
