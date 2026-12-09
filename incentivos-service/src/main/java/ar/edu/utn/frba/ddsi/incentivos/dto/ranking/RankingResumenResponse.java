package ar.edu.utn.frba.ddsi.incentivos.dto.ranking;

import ar.edu.utn.frba.ddsi.incentivos.models.analitica.RankingMensual;
import java.time.LocalDateTime;

public record RankingResumenResponse(int anio, int mes, LocalDateTime generadoEn) {
    public static RankingResumenResponse de(RankingMensual r) {
        return new RankingResumenResponse(r.getPeriodo().getAnio(), r.getPeriodo().getMes(), r.getGeneradoEn());
    }
}
