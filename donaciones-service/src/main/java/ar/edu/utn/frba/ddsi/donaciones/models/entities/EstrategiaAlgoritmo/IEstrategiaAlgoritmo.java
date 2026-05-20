package ar.edu.utn.frba.ddsi.donaciones.models.entities.EstrategiaAlgoritmo;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;

import java.util.List;

public interface IEstrategiaAlgoritmo {

    public List<EntidadBeneficiaria> rankearDonacion(Donacion donacion, List<EntidadBeneficiaria> entidades);
}
