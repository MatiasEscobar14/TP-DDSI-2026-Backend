package ar.edu.utn.frba.ddsi.donaciones.filters;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

/** Credencial de servicio limitada a una única operación de lectura. */
public class LogisticaInternaFilter extends OncePerRequestFilter {
    private final String key;
    public LogisticaInternaFilter(String key) { this.key = key; }
    @Override protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().equals("/donaciones-service/interno/donaciones/pendientes-planificacion");
    }
    @Override protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws ServletException, IOException {
        String recibida = req.getHeader("X-Service-Key");
        if (!"GET".equals(req.getMethod()) || key == null || key.isBlank() || recibida == null
                || !MessageDigest.isEqual(key.getBytes(StandardCharsets.UTF_8), recibida.getBytes(StandardCharsets.UTF_8))) {
            res.sendError(401); return;
        }
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("LOGISTICA_SERVICE", null,
                List.of(new SimpleGrantedAuthority("PLANIFICACION_INTERNA"))));
        chain.doFilter(req, res);
    }
}
