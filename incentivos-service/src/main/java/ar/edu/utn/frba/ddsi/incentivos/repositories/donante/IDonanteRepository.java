package ar.edu.utn.frba.ddsi.incentivos.repositories.donante;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;

import java.util.Optional;

public interface IDonanteRepository {
    Optional<Donante> getDonanteById(long id);
    void guardarDonante(Donante donante);
}
