package ar.edu.utn.frba.ddsi.logistica.repositories.impl;

import ar.edu.utn.frba.ddsi.logistica.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.ICamionRepository;
import ar.edu.utn.frba.ddsi.logistica.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class CamionRepository implements ICamionRepository {

    private final List<Camion> camiones = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    @Override
    public Camion save(Camion camion) {
        if (camion.getIdCamion() == null) {
            camion.setIdCamion(generadorId.siguiente());
            camiones.add(camion);
            return camion;
        }

        if (!existsById(camion.getIdCamion())) {
            throw new ResourceNotFoundException("Camión no encontrado");
        }

        camiones.removeIf(c -> c.getIdCamion().equals(camion.getIdCamion()));
        camiones.add(camion);
        return camion;
    }

    @Override
    public Optional<Camion> findById(Long id) {
        return camiones.stream()
                .filter(c -> c.getIdCamion().equals(id))
                .findFirst();
    }

    @Override
    public List<Camion> findAll() {
        return new ArrayList<>(camiones);
    }

    @Override
    public void delete(Camion camion) {
        if (!existsById(camion.getIdCamion())) {
            throw new ResourceNotFoundException("Camión no encontrado");
        }

        camiones.removeIf(c -> c.getIdCamion().equals(camion.getIdCamion()));
    }

    @Override
    public boolean existsById(Long id) {
        return camiones.stream()
            .anyMatch(c -> c.getIdCamion().equals(id));
    }
}
