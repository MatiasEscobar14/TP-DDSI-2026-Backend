package ar.edu.utn.frba.ddsi.incentivos.repositories.donante;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class DonanteRepositoryInMemory {
    private Map<Long, Donante> donantes = new HashMap<>();


    public Optional<Donante> getDonanteById(long id) {
        return Optional.ofNullable(donantes.get(id));
    }


    public void guardarDonante(Donante donante) {
        donantes.put(donante.getId(), donante);
    }
}
