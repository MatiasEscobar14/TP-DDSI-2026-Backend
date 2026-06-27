package ar.edu.utn.frba.ddsi.logistica.repositories.impl;

import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.ICamionRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class CamionRepository implements ICamionRepository {
    private final List<Camion> camiones = new ArrayList<>();
    // Si tienes un generador de IDs similar, úsalo:
    // private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    @Override
    public Camion save(Camion camion) {
        if(camion.getIdCamion() == null) {
            // Asignación de ID (puedes usar tu lógica de generador aquí)
            // camion.setIdCamion(generadorId.siguiente());
            camiones.add(camion);
            return camion;
        }

        // Si ya existe, lo reemplazamos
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
    public void deleteById(Long id) {
        camiones.removeIf(c -> c.getIdCamion().equals(id));
    }

    @Override
    public boolean existsById(Long id) {
        return camiones.stream()
                .filter(c -> c.getIdCamion() != null) // Filtra los que tengan ID nulo
                .anyMatch(c -> c.getIdCamion().equals(id));
    }
}
