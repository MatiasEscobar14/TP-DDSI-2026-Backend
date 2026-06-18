package ar.edu.utn.frba.ddsi.donaciones.config;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "algoritmo") // 🟢 CORREGIDO: Solo 'algoritmo' para que agarre las dos subramas
public class MatchmakingProperties {

    private Pesos pesos;
    private SubAtendidos subatendidos;

    @Data
    public static class Pesos {
        private Double a1;
        private Double a2;
        private Double a3;
    }

    @Data
    public static class SubAtendidos {
        private Double alpha = 1.0;
    }

    @PostConstruct
    public void validarPropiedades() {
        if (pesos == null || pesos.getA1() == null || pesos.getA2() == null || pesos.getA3() == null) {
            throw new IllegalArgumentException("Todos los pesos (a1, a2, a3) deben estar definidos.");
        }
        double suma = pesos.getA1() + pesos.getA2() + pesos.getA3();
        if (Math.abs(suma - 1.0) > 0.0001) {
            throw new IllegalArgumentException("La regla de oro falló: La suma de los pesos debe ser exactamente 1.0");
        }
        if (subatendidos == null || subatendidos.getAlpha() == null || subatendidos.getAlpha() <= 0) {
            throw new IllegalArgumentException("El factor de suavizado alpha debe ser mayor a 0");
        }
    }
}
