package ar.edu.utn.frba.ddsi.donaciones.models.entities.Matchmaking;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EstrategiaAlgoritmo.IEstrategiaAlgoritmo;

import java.util.List;
import java.util.Map;

public class ResultadoMatchmaking {
    private Map<IEstrategiaAlgoritmo, List<ResultadoMatchmaking>> propuestasPorAlgoritmos;

    public void agregarResultado(IEstrategiaAlgoritmo algoritmo, List<EntidadBeneficiaria>entidades){}
    public List<EntidadBeneficiaria> obtenerSugerenciasFiltradas(){return null;}
}

