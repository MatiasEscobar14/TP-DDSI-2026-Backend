package ar.edu.utn.frba.ddsi.common.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;

@Component
public class JwtUtil {

    public static final String CLAIM_ROL = "rol";
    public static final String CLAIM_PERMISOS = "permisos";
    public static final String CLAIM_TYPE = "type";
    public static final String CLAIM_USUARIO_ID = "usuarioId";
    public static final String TYPE_REFRESH = "refresh";

    private final Key claveFirma;

    public JwtUtil(@Value("${jwt.secret}") String claveSecreta) {
        this.claveFirma = Keys.hmacShaKeyFor(claveSecreta.getBytes(StandardCharsets.UTF_8));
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