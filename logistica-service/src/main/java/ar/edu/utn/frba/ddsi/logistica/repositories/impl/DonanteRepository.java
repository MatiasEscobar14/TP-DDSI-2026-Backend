package ar.edu.utn.frba.ddsi.logistica.repositories.impl;

import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donante;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IDonanteRepository;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class DonanteRepository implements IDonanteRepository {
    private Map<Long, Donante> donantes = new HashMap<>();

    @Override
    public Optional<Donante> getDonanteById(long id) {
        return Optional.ofNullable(donantes.get(id));
    }
}
