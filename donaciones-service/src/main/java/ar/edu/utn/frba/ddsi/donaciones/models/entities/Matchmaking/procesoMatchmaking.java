package ar.edu.utn.frba.ddsi.donaciones.models.entities.Matchmaking;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EstrategiaAlgoritmo.IEstrategiaAlgoritmo;

import java.util.List;

public class procesoMatchmaking {
    private List<IEstrategiaAlgoritmo> algoritmos;

    public ResultadoMatchmaking procesarAsignacion(Donacion donacion, List<EntidadBeneficiaria> entidades){return null;}
}
