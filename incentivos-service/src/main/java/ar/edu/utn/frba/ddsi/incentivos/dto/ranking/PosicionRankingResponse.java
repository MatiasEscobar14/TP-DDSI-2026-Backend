package ar.edu.utn.frba.ddsi.incentivos.dto.ranking;

import ar.edu.utn.frba.ddsi.incentivos.models.analitica.PosicionRanking;

public record PosicionRankingResponse(int posicion, Long donanteId, String nombre, long misionesCompletadas) {
    public static PosicionRankingResponse de(PosicionRanking p) {
        return new PosicionRankingResponse(p.getPosicion(), p.getDonanteId(), p.getNombre(), p.getMisionesCompletadas());
    }
}
