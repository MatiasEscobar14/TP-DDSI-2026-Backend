package ar.edu.utn.frba.ddsi.donaciones.models.entities.Algoritmos;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;

import java.util.List;

public interface IAlgoritmo {

    public List<EntidadBeneficiaria> rankearDonacion(Donacion donacion, List<EntidadBeneficiaria> entidades);
}
