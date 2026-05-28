package ar.edu.utn.frba.ddsi.incentivos.repositories.donaciones;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;

import java.util.Optional;

public interface IDonacionesRepository {
    void guardarDonacion(Donacion donacion);
}
