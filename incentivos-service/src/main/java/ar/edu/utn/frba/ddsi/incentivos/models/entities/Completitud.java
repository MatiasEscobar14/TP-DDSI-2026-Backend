package ar.edu.utn.frba.ddsi.incentivos.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.interfaces.TipoMision;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
public class Completitud implements TipoMision {
    private Integer categoriasDistintasRequeridas;
    private Integer puntosPorCompletar;

    @Override
    public Integer calcularPuntos(List<Donacion> donaciones) {
        if (donaciones == null) return 0;

        long cantidadCategorias = donaciones.stream()
                .map(d -> d.getSubCategoria().getNombre())
                .distinct()
                .count();

        return (cantidadCategorias >= categoriasDistintasRequeridas) ? puntosPorCompletar : 0;
    }
}
