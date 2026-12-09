package ar.edu.utn.frba.ddsi.incentivos.dto.ranking;

import ar.edu.utn.frba.ddsi.incentivos.models.analitica.RankingMensual;
import java.time.LocalDateTime;
import java.util.List;

public record RankingResponse(int anio, int mes, LocalDateTime generadoEn, boolean provisional,
        List<PosicionRankingResponse> posiciones, List<PosicionRankingResponse> primerosTres) {
    public static RankingResponse de(RankingMensual ranking, boolean provisional) {
        return new RankingResponse(ranking.getPeriodo().getAnio(), ranking.getPeriodo().getMes(), ranking.getGeneradoEn(),
                provisional, ranking.getPosiciones().stream().map(PosicionRankingResponse::de).toList(),
                ranking.primerosTres().stream().map(PosicionRankingResponse::de).toList());
    }
}
