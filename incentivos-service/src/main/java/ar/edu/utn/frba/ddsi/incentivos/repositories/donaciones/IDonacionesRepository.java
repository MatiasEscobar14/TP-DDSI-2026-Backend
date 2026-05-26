package ar.edu.utn.frba.ddsi.incentivos.repositories.donaciones;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;

public interface IDonacionesRepository {
    void save(Donacion donacion);
}
