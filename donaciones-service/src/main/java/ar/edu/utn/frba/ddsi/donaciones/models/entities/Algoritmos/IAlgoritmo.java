package ar.edu.utn.frba.ddsi.donaciones.models.entities.Algoritmos;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Necesidad;

import java.util.List;
import java.util.stream.Collectors;

public interface IAlgoritmo {

    public List<Necesidad> rankearDonacion(Donacion donacion, List<EntidadBeneficiaria> entidades);

}