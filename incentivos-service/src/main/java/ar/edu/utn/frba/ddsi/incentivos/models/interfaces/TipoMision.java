package ar.edu.utn.frba.ddsi.incentivos.models.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import java.util.List;

public interface TipoMision {
    Integer calcularPuntos(List<Donacion> donaciones);
}
