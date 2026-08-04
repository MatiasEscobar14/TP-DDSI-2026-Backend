package ar.edu.utn.frba.ddsi.logistica.models.entites.adapters;

import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;

import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Ruta;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;


@Component
public class AdapterGeneradorRutas implements IGeneradorRutas {
    private final AdaptadoGenerador adaptadoGenerador;

    public AdapterGeneradorRutas(AdaptadoGenerador adaptadoGenerador) {
        this.adaptadoGenerador = adaptadoGenerador;
    }

    @Override
    public List<Ruta> planificar(List<Donacion> donaciones, List<Camion> camiones) {
        adaptadoGenerador.generarRuta(camiones, donaciones);
        return new ArrayList<>();
    }
}
