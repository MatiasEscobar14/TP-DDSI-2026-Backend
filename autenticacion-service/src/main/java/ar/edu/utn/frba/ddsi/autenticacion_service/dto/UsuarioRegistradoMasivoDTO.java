package ar.edu.utn.frba.ddsi.autenticacion_service.dto;

import ar.edu.utn.frba.ddsi.autenticacion_service.models.entities.Rol;

public record UsuarioRegistradoMasivoDTO(
        Long usuarioId,
        String nombreDeUsuario,
        Rol rol
) {
}
