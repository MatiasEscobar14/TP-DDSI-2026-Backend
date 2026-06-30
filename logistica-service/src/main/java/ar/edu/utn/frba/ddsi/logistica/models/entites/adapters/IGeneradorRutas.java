package ar.edu.utn.frba.ddsi.logistica.models.entites.adapters;

import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Ruta;

import java.util.List;

public interface IGeneradorRutas {

    public List<Ruta> planificar(List<Donacion> donaciones, List<Camion> camiones);
}
