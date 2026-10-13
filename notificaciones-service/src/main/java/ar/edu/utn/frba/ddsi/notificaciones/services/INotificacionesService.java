package ar.edu.utn.frba.ddsi.notificaciones.services;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;

import java.util.List;

public interface INotificacionesService {
    List<Notificacion> obtenerNotificacionesPorUsuario(String contacto);
    Notificacion obtenerPorID(Long id);
}
