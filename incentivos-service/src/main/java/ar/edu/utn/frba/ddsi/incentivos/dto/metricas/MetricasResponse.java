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
}
