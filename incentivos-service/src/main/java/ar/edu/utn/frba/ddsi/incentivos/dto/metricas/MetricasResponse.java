package ar.edu.utn.frba.ddsi.incentivos.dto.metricas;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter @Setter
@AllArgsConstructor
public class MetricasResponse {
    private Integer totalDonacionesHistoricas;
    private Integer donacionesMesActual;
    private Integer donacionesMesAnterior;
    private Map<String, Integer> donacionesPorMes;
    private Integer misionesCompletadas;
    private Integer diferenciaMensual;
    private Double variacionMensualPorcentual;
    private Integer entregasExitosas;
    private Integer organizacionesAsistidas;
    private Integer posicionRankingMensual;
    private String periodoRankingMensual;

    public MetricasResponse(Integer totalDonacionesHistoricas, Integer donacionesMesActual, Integer donacionesMesAnterior,
                            Map<String, Integer> donacionesPorMes, Integer misionesCompletadas) {
        this(totalDonacionesHistoricas, donacionesMesActual, donacionesMesAnterior, donacionesPorMes,
                misionesCompletadas, null, null, null, null, null, null);
    }

    public static MetricasResponse de(ar.edu.utn.frba.ddsi.incentivos.models.analitica.EstadisticasDonante e,
                                      Integer posicionRanking) {
        return new MetricasResponse(e.totalDonacionesHistoricas(), e.mensuales().donaciones(),
                e.mensuales().donacionesAnteriores(), e.donacionesPorMes(), e.misionesCompletadas(),
                e.mensuales().diferencia(), e.mensuales().variacionPorcentual(), e.entregasExitosas(),
                e.organizacionesAsistidas(), posicionRanking, e.mensuales().periodo().toString());
    }
}
