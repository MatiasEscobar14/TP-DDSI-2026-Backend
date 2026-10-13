package ar.edu.utn.frba.ddsi.notificaciones.controllers;


import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionResponseDTO;
import ar.edu.utn.frba.ddsi.notificaciones.services.INotificacionesService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
    public List<NotificacionResponseDTO> obtenerNotificacionesPorUsuario(@RequestParam String contacto) {
        return this.notificacionesService.obtenerNotificacionesPorUsuario(contacto);
    }

    @GetMapping("/{id}")
    public NotificacionResponseDTO obtenerNotificacionPorId(@PathVariable Long id) {
        return this.notificacionesService.obtenerPorID(id);
    }
}
