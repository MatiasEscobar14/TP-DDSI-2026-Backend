package ar.edu.utn.frba.ddsi.incentivos.models.analitica;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "rankings_mensuales")
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class RankingMensual {
    @EmbeddedId
    private Periodo periodo;
    @Version
    private Long version;
    @Column(name = "generado_en", nullable = false)
    private LocalDateTime generadoEn;
    @ElementCollection
    @CollectionTable(name = "posiciones_ranking", joinColumns = {
            @JoinColumn(name = "anio", referencedColumnName = "anio"),
            @JoinColumn(name = "mes", referencedColumnName = "mes")},
            uniqueConstraints = @UniqueConstraint(columnNames = {"anio", "mes", "donante_id"}))
    @OrderColumn(name = "orden")
    private List<PosicionRanking> posiciones = new ArrayList<>();

    public static RankingMensual generar(Periodo periodo, List<ActividadMensualDonante> actividades, LocalDateTime fecha) {
        RankingMensual ranking = new RankingMensual();
        ranking.periodo = periodo;
        ranking.generadoEn = fecha;
        List<ActividadMensualDonante> ordenadas = actividades.stream()
                .filter(a -> a.misionesCompletadas() > 0)
                .sorted(Comparator.comparingLong((ActividadMensualDonante a) -> a.misionesCompletadas()).reversed()
                        .thenComparing(ActividadMensualDonante::donanteId)).toList();
        for (int i = 0; i < ordenadas.size(); i++) ranking.posiciones.add(new PosicionRanking(i + 1, ordenadas.get(i)));
        return ranking;
    }
    public List<PosicionRanking> getPosiciones() { return Collections.unmodifiableList(posiciones); }
    public List<PosicionRanking> primerosTres() { return posiciones.stream().limit(3).toList(); }
    public Integer posicionDe(Long donanteId) {
        return posiciones.stream().filter(p -> p.getDonanteId().equals(donanteId))
                .map(PosicionRanking::getPosicion).findFirst().orElse(null);
    }
}
