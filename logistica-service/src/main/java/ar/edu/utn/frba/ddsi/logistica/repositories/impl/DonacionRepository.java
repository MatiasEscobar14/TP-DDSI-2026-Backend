package ar.edu.utn.frba.ddsi.logistica.repositories.impl;

import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IDonacionRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class DonacionRepository implements IDonacionRepository {
    private List<Donacion> donaciones = new ArrayList<>();
    @Override
    public void guardarDonacion(Donacion donacion) {
        donaciones.add(donacion);
    }
}
