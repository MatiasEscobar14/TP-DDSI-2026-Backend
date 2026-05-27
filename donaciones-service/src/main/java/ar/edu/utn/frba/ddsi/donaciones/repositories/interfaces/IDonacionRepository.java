package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import java.util.List;

public interface IDonacionRepository {
    List<Donacion> buscarDonacionesPendientes();
}
