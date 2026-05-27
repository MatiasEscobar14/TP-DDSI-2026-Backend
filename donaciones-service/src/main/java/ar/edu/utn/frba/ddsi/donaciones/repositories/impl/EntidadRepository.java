package ar.edu.utn.frba.ddsi.donaciones.repositories.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IEntidadRepository;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;

@Repository
public class EntidadRepository implements IEntidadRepository {

    @Override
    public List<EntidadBeneficiaria> obtenerTodas() {
        //TODO
        return new ArrayList<>();
    }
}
