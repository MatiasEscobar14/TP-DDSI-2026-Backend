package ar.edu.utn.frba.ddsi.donaciones.repositories.impl;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IEntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class EntidadBeneficiariaRepository implements IEntidadBeneficiariaRepository {

    private final List<EntidadBeneficiaria> entidades = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    @Override
    public EntidadBeneficiaria save(EntidadBeneficiaria entidad) {
        if(entidad.getId() == null) {

            entidad.setId(generadorId.siguiente());
            entidades.add(entidad);

            return entidad;
        }

        if(!existsById(entidad.getId())) {
            throw new ResourceNotFoundException("Entidad beneficiaria no encontrada");
        }

        entidades.removeIf(e -> e.getId().equals(entidad.getId()));
        entidades.add(entidad);
        return entidad;
    }

    @Override
    public Optional<EntidadBeneficiaria> findById(Long id) {
        return entidades.stream()
            .filter(e -> e.getId().equals(id))
            .findFirst();
    }

    @Override
    public List<EntidadBeneficiaria> findAll() {
        return new ArrayList<>(entidades);
    }

    @Override
    public void delete(EntidadBeneficiaria entidad) {
        if(!existsById(entidad.getId())) {
            throw new ResourceNotFoundException("Entidad beneficiaria no encontrada");
        }

        entidades.removeIf(e -> e.getId().equals(entidad.getId()));
    }

    @Override
    public boolean existsById(Long id) {
        return entidades.stream()
            .anyMatch(e -> e.getId().equals(id));
    }
}
