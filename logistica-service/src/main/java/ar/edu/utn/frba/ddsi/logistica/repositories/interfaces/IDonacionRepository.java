package ar.edu.utn.frba.ddsi.logistica.repositories.interfaces;

import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion;

public interface IDonacionRepository {
    void guardarDonacion(Donacion donacion);
}
