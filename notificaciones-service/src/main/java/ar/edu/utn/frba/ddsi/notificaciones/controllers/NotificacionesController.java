package ar.edu.utn.frba.ddsi.notificaciones.controllers;


import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionResponseDTO;
import ar.edu.utn.frba.ddsi.notificaciones.security.UsuarioToken;
import ar.edu.utn.frba.ddsi.notificaciones.services.INotificacionesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/notificaciones")
@RequiredArgsConstructor
public class NotificacionesController {

    private final INotificacionesService notificacionesService;

    // El usuario sale del token, nunca de un parametro: cada uno ve solo sus notificaciones
    @GetMapping
    @PreAuthorize("hasAuthority('CONSULTAR_NOTIFICACIONES')")
    public List<NotificacionResponseDTO> obtenerMisNotificaciones(@AuthenticationPrincipal UsuarioToken usuario) {
        return this.notificacionesService.obtenerNotificacionesDelUsuario(usuario.usuarioId());
    }

    // 404 tanto si no existe como si es de otro usuario, para no revelar que el id existe
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('CONSULTAR_NOTIFICACIONES')")
    public ResponseEntity<NotificacionResponseDTO> obtenerNotificacionPorId(@PathVariable Long id,
                                                                            @AuthenticationPrincipal UsuarioToken usuario) {
        return ResponseEntity.of(this.notificacionesService.obtenerPorIdDelUsuario(id, usuario.usuarioId()));
    }
}
