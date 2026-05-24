package ar.edu.utn.frba.ddsi.donaciones.models.entities.Algoritmos;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;

import java.util.List;
import java.util.stream.Collectors;

public class CompatibilidadSemantica implements IAlgoritmo{
    @Override
    public List<EntidadBeneficiaria> rankearDonacion(Donacion donacion, List<EntidadBeneficiaria>entidades){
        //TODO
        return  entidades.stream().
                filter(entidad->entidad.leSirveSubCategoria(donacion.getSubCategoria()))
                .limit(10)
                .collect(Collectors.toList());
    }
}
