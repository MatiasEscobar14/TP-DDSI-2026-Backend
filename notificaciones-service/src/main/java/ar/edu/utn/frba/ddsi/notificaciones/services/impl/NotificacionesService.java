package ar.edu.utn.frba.ddsi.notificaciones.services.impl;

import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionResponseDTO;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.INotificacionRepository;
import ar.edu.utn.frba.ddsi.notificaciones.services.INotificacionesService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class NotificacionesService implements INotificacionesService {

    private final INotificacionRepository notificacionRepository;

    public NotificacionesService(INotificacionRepository notificacionRepository) {
        this.notificacionRepository = notificacionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificacionResponseDTO> obtenerNotificacionesDelUsuario(Long usuarioId) {
        return this.notificacionRepository.findByUsuarioId(usuarioId).stream()
                .map(NotificacionResponseDTO::de)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<NotificacionResponseDTO> obtenerPorIdDelUsuario(Long id, Long usuarioId) {
        return this.notificacionRepository.findByIdAndUsuarioId(id, usuarioId)
                .map(NotificacionResponseDTO::de);
    }
}
