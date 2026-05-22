package ar.edu.utn.frba.ddsi.incentivos.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.interfaces.TipoMision;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
public class DonacionesExitosas implements TipoMision {
    private Integer cantidadDonacionesExitosasRequeridas;
    private Integer puntosPorCompletar;

    @Override
    public Integer calcularPuntos(List<Donacion> donaciones) {
        if (donaciones == null) return 0;

        long cantidadExitosas = donaciones.stream()
                .filter(Donacion::isRecibida)
                .count();

        return (cantidadExitosas >= cantidadDonacionesExitosasRequeridas) ? puntosPorCompletar : 0;
    }
}
