package ar.edu.utn.frba.ddsi.logistica.crons;

import ar.edu.utn.frba.ddsi.logistica.services.impl.GeneradorRutasV2;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class GeneradorRutasCron {
    private final GeneradorRutasV2 generadorRutas;

    @Scheduled(cron = "${logistica.planificacion.cron:0 0 2 * * *}",
            zone = "${logistica.planificacion.zona:America/Argentina/Buenos_Aires}")
    public void planificarProximaJornada() {
        try {
            generadorRutas.planificar();
        } catch (Exception e) {
            log.error("No se pudieron generar las rutas para la próxima jornada", e);
        }
    }
}
