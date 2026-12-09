package ar.edu.utn.frba.ddsi.logistica.services.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class EnlaceSeguimiento {
    private final String template;
    public EnlaceSeguimiento(@Value("${logistica.seguimiento.url-template:}") String template) { this.template = template; }
    public String paraRuta(String id) {
        if (template == null || !template.contains("{rutaId}"))
            throw new IllegalStateException("Configurar SEGUIMIENTO_URL_TEMPLATE con {rutaId} según el contrato del frontend");
        String url = template.replace("{rutaId}", URLEncoder.encode(id, StandardCharsets.UTF_8));
        URI uri = URI.create(url);
        if (uri.getHost() == null || !("https".equals(uri.getScheme()) || "http".equals(uri.getScheme())))
            throw new IllegalStateException("El enlace de seguimiento debe ser una URL HTTP(S) absoluta");
        return url;
    }
}
