package ar.edu.utn.frba.ddsi.logistica.filters;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.regex.Pattern;

/**
 * Autentica a los dispositivos GPS de los camiones (alternativa 1 del monitoreo en tiempo real).
 * Un equipo GPS no inicia sesión, así que en lugar de JWT envía una API key fija en el header X-Device-Key.
 * Solo aplica a POST /api/logistica/{camionId}/ubicacion.
 */
public class DispositivoApiKeyFilter extends OncePerRequestFilter {

    public static final String HEADER = "X-Device-Key";
    private static final Pattern RUTA_UBICACION = Pattern.compile("^/api/logistica/[^/]+/ubicacion/?$");

    private final byte[] apiKeyEsperada;

    public DispositivoApiKeyFilter(String apiKey) {
        this.apiKeyEsperada = apiKey.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !("POST".equalsIgnoreCase(request.getMethod())
                && RUTA_UBICACION.matcher(request.getRequestURI()).matches());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String apiKey = request.getHeader(HEADER);
        if (apiKey == null || !MessageDigest.isEqual(apiKey.getBytes(StandardCharsets.UTF_8), apiKeyEsperada)) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "API key de dispositivo inválida");
            return;
        }
        filterChain.doFilter(request, response);
    }
}
