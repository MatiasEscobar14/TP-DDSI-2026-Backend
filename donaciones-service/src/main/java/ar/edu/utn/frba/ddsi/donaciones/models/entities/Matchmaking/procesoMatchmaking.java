package ar.edu.utn.frba.ddsi.donaciones.models.entities.Matchmaking;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Algoritmos.IAlgoritmo;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Necesidad;
import java.util.concurrent.CompletableFuture;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class procesoMatchmaking {
    private final List<IAlgoritmo> algoritmos;

    public procesoMatchmaking(List<IAlgoritmo> algoritmos) {
        this.algoritmos = algoritmos;
    }

    //TODO: no estoy seguro que este bien esto de asincrónico
    public CompletableFuture<List<Necesidad>> procesarDonacion(Donacion donacion, List<EntidadBeneficiaria> entidades) {
        return CompletableFuture.supplyAsync(() -> {

            List<List<Necesidad>> todosLosTop10 = algoritmos.stream()
                    .map(algoritmo -> algoritmo.rankearDonacion(donacion, entidades).stream()
                            .limit(10)
                            .collect(Collectors.toList()))
                    .collect(Collectors.toList());

            return consolidarResultados(todosLosTop10);
        });
    }

    public List<Necesidad> consolidarResultados(List<List<Necesidad>> todosLosTop10) {
        if (todosLosTop10 == null || todosLosTop10.isEmpty()) {
            return new ArrayList<>();
        }
        List<Necesidad> coincidenciasTotales = obtenerInterseccion(todosLosTop10);
        if (!coincidenciasTotales.isEmpty()) {
            return coincidenciasTotales;
        }
        return obtenerUnionSinDuplicados(todosLosTop10);
    }

    public List<Necesidad> obtenerInterseccion(List<List<Necesidad>> rankings) {
        if (rankings == null || rankings.isEmpty()) {
            return new ArrayList<>();
        }
        List<Necesidad> resultado = new ArrayList<>(rankings.getFirst());
        rankings.forEach(resultado::retainAll);
        return resultado;
    }

    public List<Necesidad> obtenerUnionSinDuplicados(List<List<Necesidad>> rankings) {
        return rankings.stream()
                .flatMap(List::stream)
                .distinct()
                .collect(Collectors.toList());
    }
}