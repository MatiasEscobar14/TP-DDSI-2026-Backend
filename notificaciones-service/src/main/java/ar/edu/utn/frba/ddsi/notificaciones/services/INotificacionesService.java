package ar.edu.utn.frba.ddsi.notificaciones.services;

import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionResponseDTO;

import java.util.List;

public interface INotificacionesService {
    List<NotificacionResponseDTO> obtenerNotificacionesPorUsuario(String contacto);
    NotificacionResponseDTO obtenerPorID(Long id);
}
