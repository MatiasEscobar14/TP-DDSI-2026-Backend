package ar.edu.utn.frba.ddsi.common.ratelimit;


import lombok.*;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Getter @Setter
@ConfigurationProperties(prefix = "ratelimit")
public class RateLimitProperties {
    private boolean enabled = true;
    private Regla porDefecto = new Regla("default", null, "/**", 60, Duration.ofMinutes(1));
    private List<Regla> reglas= new ArrayList<>();
    private List<String> excluidas = List.of("/error", "/swagger-ui/**", "/v3/api-docs/**");

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class Regla {
        private String nombre;
        private String metodo;      // null = cualquier método
        private String patron;      // ej: /api/auth/login
        private long capacidad;
        private Duration periodo;
    }
}
