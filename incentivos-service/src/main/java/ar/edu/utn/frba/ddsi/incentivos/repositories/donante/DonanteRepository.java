package ar.edu.utn.frba.ddsi.incentivos.repositories.donante;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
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

    @Override
    public void guardarDonante(Donante donante) {
        donantes.put(donante.getId(), donante);
    }
}
