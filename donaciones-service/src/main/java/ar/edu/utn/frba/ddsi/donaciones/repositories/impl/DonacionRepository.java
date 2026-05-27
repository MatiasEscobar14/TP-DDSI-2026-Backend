package ar.edu.utn.frba.ddsi.donaciones.repositories.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IDonacionRepository;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;

@Repository
public class DonacionRepository implements IDonacionRepository {

    @Override
    public List<Donacion> buscarDonacionesPendientes() {
        //TODO
        return new ArrayList<>();
    }
}
