package ar.edu.utn.frba.ddsi.notificaciones.filters;

import ar.edu.utn.frba.ddsi.common.utils.JwtUtil;
import ar.edu.utn.frba.ddsi.notificaciones.security.UsuarioToken;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String encabezadoAutorizacion = request.getHeader("Authorization");
        if (encabezadoAutorizacion != null && encabezadoAutorizacion.startsWith("Bearer ")) {
            String token = encabezadoAutorizacion.substring(7);
            try {
                Claims claims = jwtUtil.parsearClaims(token);

                if (JwtUtil.TYPE_REFRESH.equals(claims.get(JwtUtil.CLAIM_TYPE))) {
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token invalido");
                    return;
                }

                UsernamePasswordAuthenticationToken authenticationToken =
                        new UsernamePasswordAuthenticationToken(usuarioToken(claims), null, construirAuthorities(claims));
                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            } catch (Exception e) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token invalido");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    // jjwt lee los numeros chicos del claim como Integer: se convierte desde Number
    private UsuarioToken usuarioToken(Claims claims) {
        Number usuarioId = claims.get(JwtUtil.CLAIM_USUARIO_ID, Number.class);
        return new UsuarioToken(usuarioId != null ? usuarioId.longValue() : null, claims.getSubject());
    }

    private List<GrantedAuthority> construirAuthorities(Claims claims) {
        List<GrantedAuthority> authorities = new ArrayList<>();

        String rol = claims.get(JwtUtil.CLAIM_ROL, String.class);
        if (rol != null) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + rol));
        }

        List<?> permisos = claims.get(JwtUtil.CLAIM_PERMISOS, List.class);
        if (permisos != null) {
            permisos.forEach(permiso -> authorities.add(new SimpleGrantedAuthority(String.valueOf(permiso))));
        }

        return authorities;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getRequestURI().equals("/error");
    }
}
