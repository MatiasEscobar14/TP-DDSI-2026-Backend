package ar.edu.utn.frba.ddsi.incentivos.config;

import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import java.time.*;

@Configuration
public class AnaliticaConfig {
    @Bean
    public Clock relojAnalitica(@Value("${incentivos.analitica.zona:America/Argentina/Buenos_Aires}") String zona) {
        return Clock.system(ZoneId.of(zona));
    }
}
