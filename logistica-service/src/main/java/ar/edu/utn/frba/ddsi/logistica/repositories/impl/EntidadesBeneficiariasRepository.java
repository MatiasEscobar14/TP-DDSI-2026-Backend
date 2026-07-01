package ar.edu.utn.frba.ddsi.logistica.repositories.impl;

import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IEntidadesBeneficiariasRepository;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class EntidadesBeneficiariasRepository implements IEntidadesBeneficiariasRepository {
    private Map<Long, EntidadBeneficiaria> entidades = new HashMap<>();

    @Override
    public Optional<EntidadBeneficiaria> getEntidadById(long id) {
        return Optional.ofNullable(entidades.get(id));
    }
}
