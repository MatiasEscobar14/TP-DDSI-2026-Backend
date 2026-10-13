package ar.edu.utn.frba.ddsi.notificaciones.controllers;


import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.services.INotificacionesService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/notificaciones")
@RequiredArgsConstructor
public class NotificacionesController {

    private final INotificacionesService notificacionesService;

    @GetMapping
    public List<Notificacion> obtenerNotificacionesPorUsuario(@RequestParam String contacto) {
        return this.notificacionesService.obtenerNotificacionesPorUsuario(contacto);
    }

    @GetMapping
    public Notificacion obtenerNotificacionPorId(@RequestParam Long id) {
        return this.notificacionesService.obtenerPorID(id);
    }
}
