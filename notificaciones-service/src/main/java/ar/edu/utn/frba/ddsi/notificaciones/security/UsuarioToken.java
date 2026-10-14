package ar.edu.utn.frba.ddsi.notificaciones.security;

/**
 * Usuario autenticado por el access token: queda como principal de la petición
 * (ver JwtAuthenticationFilter) para que los controllers conozcan su usuarioId.
 */
public record UsuarioToken(Long usuarioId, String username) {
}
