package ar.edu.utn.frba.ddsi.logistica.repositories.interfaces;

import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donante;

import java.util.Optional;

public interface IDonanteRepository {
    Optional<Donante> getDonanteById(long id);
}
