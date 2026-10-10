package ar.edu.utn.frba.ddsi.autenticacion_service.utils;

import ar.edu.utn.frba.ddsi.autenticacion_service.models.entities.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class JwtUtil {

    public static final String CLAIM_ROL = "rol";
    public static final String CLAIM_PERMISOS = "permisos";
    public static final String CLAIM_TYPE = "type";
    public static final String CLAIM_USUARIO_ID = "usuarioId";
    public static final String TYPE_REFRESH = "refresh";

    private static final long TIEMPO_VALIDEZ_ACCESS_TOKEN = 60 * 60 * 1000;
    private static final long TIEMPO_VALIDEZ_REFRESH_TOKEN = 7 * 24 * 60 * 60 * 1000;

    private final Key claveFirma;

    public JwtUtil(@Value("${jwt.secret}") String claveSecreta) {
        this.claveFirma = Keys.hmacShaKeyFor(claveSecreta.getBytes(StandardCharsets.UTF_8));
    }

    public String generarAccessToken(Usuario usuario) {
        List<String> nombresPermisos = usuario.getPermisos().stream()
                .map(Enum::name)
                .collect(Collectors.toList());

        long tiempoActual = System.currentTimeMillis();

        return Jwts.builder()
                .setSubject(usuario.getNombreDeUsuario())
                .setIssuer("autenticacion-service")
                .claim(CLAIM_USUARIO_ID, usuario.getId())
                .claim(CLAIM_ROL, usuario.getRol().name())
                .claim(CLAIM_PERMISOS, nombresPermisos)
                .setIssuedAt(new Date(tiempoActual))
                .setExpiration(new Date(tiempoActual + TIEMPO_VALIDEZ_ACCESS_TOKEN))
                .signWith(claveFirma, SignatureAlgorithm.HS256)
                .compact();
    }

    public String generarRefreshToken(String nombreDeUsuario) {
        long tiempoActual = System.currentTimeMillis();

        return Jwts.builder()
                .setSubject(nombreDeUsuario)
                .setIssuer("autenticacion-service")
                .setIssuedAt(new Date(tiempoActual))
                .setExpiration(new Date(tiempoActual + TIEMPO_VALIDEZ_REFRESH_TOKEN))
                .claim(CLAIM_TYPE, TYPE_REFRESH)
                .signWith(claveFirma, SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims parsearClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(claveFirma)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public String validarToken(String token) {
        return parsearClaims(token).getSubject();
    }
}
