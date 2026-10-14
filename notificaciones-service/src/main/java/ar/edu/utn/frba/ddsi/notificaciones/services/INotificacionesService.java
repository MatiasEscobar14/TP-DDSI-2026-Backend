package ar.edu.utn.frba.ddsi.notificaciones.services;

import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionResponseDTO;

import java.util.List;
import java.util.Optional;

public interface INotificacionesService {
    List<NotificacionResponseDTO> obtenerNotificacionesDelUsuario(Long usuarioId);
    Optional<NotificacionResponseDTO> obtenerPorIdDelUsuario(Long id, Long usuarioId);
}
