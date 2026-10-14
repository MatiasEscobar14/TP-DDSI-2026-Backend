package ar.edu.utn.frba.ddsi.donaciones.security;

/**
 * Usuario autenticado por el access token: queda como principal de la petición
 * (ver JwtAuthenticationFilter) para que Propietario y los controllers conozcan su usuarioId.
 */
public record UsuarioToken(Long usuarioId, String username) {
}
