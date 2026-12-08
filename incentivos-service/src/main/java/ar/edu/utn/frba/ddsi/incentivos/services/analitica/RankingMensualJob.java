package ar.edu.utn.frba.ddsi.incentivos.services.analitica;

import ar.edu.utn.frba.ddsi.incentivos.models.analitica.Periodo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.scheduling.annotation.Scheduled;
import java.time.*;

@Component
@RequiredArgsConstructor
public class RankingMensualJob {
    private final RankingService rankings;
    private final Clock reloj;

    // Reintenta diariamente el cierre anterior: es inocuo si ya está generado.
    @Scheduled(cron = "${incentivos.ranking.cron:0 5 0 * * *}",
            zone = "${incentivos.analitica.zona:America/Argentina/Buenos_Aires}")
    public void generarMesAnterior() {
        rankings.generar(Periodo.de(LocalDate.now(reloj)).anterior());
    }
}
