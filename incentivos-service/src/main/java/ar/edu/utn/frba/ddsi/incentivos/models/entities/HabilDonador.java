package ar.edu.utn.frba.ddsi.incentivos.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.interfaces.TipoMision;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
public class HabilDonador implements TipoMision {
    private Integer cantidadMinimaBienes;
    private Integer puntosPorCompletar;

    @Override
    public Integer calcularPuntos(List<Donacion> donaciones) {
        if (donaciones == null) return 0;

        boolean cumpleCondicion = donaciones.stream()
                .anyMatch(d -> d.getBienes().stream()
                        .mapToInt(Bien::getCantidad)
                        .sum() >= cantidadMinimaBienes);

        return cumpleCondicion ? puntosPorCompletar : 0;
    }

}
