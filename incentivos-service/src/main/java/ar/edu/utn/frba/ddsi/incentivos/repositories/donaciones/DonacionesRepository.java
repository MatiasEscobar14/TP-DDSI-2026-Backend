package ar.edu.utn.frba.ddsi.incentivos.repositories.donaciones;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class DonacionesRepository implements IDonacionesRepository {
    private List<Donacion> donaciones = new ArrayList<>();

    @Override
    public void guardarDonacion(Donacion donacion) {
        donaciones.add(donacion); // solo insert
    }
}
