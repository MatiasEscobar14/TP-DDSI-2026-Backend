package ar.edu.utn.frba.ddsi.donaciones.models.entities.EstrategiaAlgoritmo;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;

import java.util.List;

public class CompatibilidadSemantica implements IEstrategiaAlgoritmo{
    @Override
    public List<EntidadBeneficiaria> rankearDonacion(Donacion donacion, List<EntidadBeneficiaria>entidades){return null;}
}
