package ar.edu.utn.frba.ddsi.incentivos.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.interfaces.TipoMision;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
public class Racha implements TipoMision {
    private Integer mesesConsecutivosRequeridos;
    private Integer puntosPorCompletar;

    @Override
    public Integer calcularPuntos(List<Donacion> donaciones) {
        if (donaciones == null || donaciones.isEmpty()) return 0;

        Set<LocalDate> mesesDonados = donaciones.stream()
                .map(d -> d.getFecha().withDayOfMonth(1))
                .collect(Collectors.toSet());

        List<LocalDate> mesesOrdenados = mesesDonados.stream()
                .sorted(Comparator.reverseOrder())
                .collect(Collectors.toList());

        int rachaActual = 0;
        if (!mesesOrdenados.isEmpty()) {
            rachaActual = 1;
            for (int i = 0; i < mesesOrdenados.size() - 1; i++) {
                if (mesesOrdenados.get(i).minusMonths(1).equals(mesesOrdenados.get(i + 1))) {
                    rachaActual++;
                } else {
                    break;
                }
            }
        }

        return (rachaActual >= mesesConsecutivosRequeridos) ? puntosPorCompletar : 0;
    }
}
