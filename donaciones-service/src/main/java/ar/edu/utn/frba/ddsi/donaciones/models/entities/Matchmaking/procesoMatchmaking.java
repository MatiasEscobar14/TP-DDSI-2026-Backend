package ar.edu.utn.frba.ddsi.donaciones.models.entities.Matchmaking;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Algoritmos.IAlgoritmo;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class procesoMatchmaking {
    private final List<IAlgoritmo> algoritmos;

    public  procesoMatchmaking(List<IAlgoritmo> algoritmos){
        this.algoritmos = algoritmos;
    }

    public List<EntidadBeneficiaria> procesarDonacion(Donacion donacion, List<EntidadBeneficiaria> entidades) {

        List<List<EntidadBeneficiaria>> todosLosRankings = algoritmos.stream().map(algoritmo -> algoritmo.rankearDonacion(donacion,entidades)).collect(Collectors.toList());

        return consolidarResultados(todosLosRankings);
    }

    public List<EntidadBeneficiaria> consolidarResultados(List<List<EntidadBeneficiaria>> todosLosRankings){
        if(todosLosRankings == null || todosLosRankings.isEmpty()){
            return new ArrayList<>();
        }
        List<EntidadBeneficiaria> coincidenciasTotales = obtenerInterseccion(todosLosRankings);

        if(!coincidenciasTotales.isEmpty()){
            return coincidenciasTotales;
        }
        return obtenerUnionSinDuplicados(todosLosRankings);
    }
    public List<EntidadBeneficiaria> obtenerInterseccion(List<List<EntidadBeneficiaria>> rankings){
        List<EntidadBeneficiaria> resultado = new ArrayList<>(rankings.getFirst());
        rankings.forEach(resultado :: retainAll);
        return resultado;
    }
    public List<EntidadBeneficiaria> obtenerUnionSinDuplicados(List<List<EntidadBeneficiaria>> rankings){
       return rankings.stream().flatMap(List::stream).distinct().collect(Collectors.toList());
    }
}
