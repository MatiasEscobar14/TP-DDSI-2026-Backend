package ar.edu.utn.frba.ddsi.donaciones.models.entities.Matchmaking;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Algoritmos.IAlgoritmo;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IResultadoMatchmakingRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class procesoMatchmaking {
    private final List<IAlgoritmo> algoritmos;
    private final IResultadoMatchmakingRepository resultadoRepository;


    public procesoMatchmaking(List<IAlgoritmo> algoritmos, IResultadoMatchmakingRepository resultadoRepository) {
        this.algoritmos = algoritmos;
        this.resultadoRepository = resultadoRepository;
    }

    public List<Necesidad> procesarDonacion(Donacion donacion, List<EntidadBeneficiaria> entidades) {
        List<List<Necesidad>> todosLosTop10 = algoritmos.stream()
                .map(algoritmo -> algoritmo.rankearDonacion(donacion, entidades).stream()
                        .limit(10)
                        .collect(Collectors.toList()))
                .collect(Collectors.toList());

        return consolidarResultados(todosLosTop10);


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
        if (rankings.stream().anyMatch(List::isEmpty)) {
            return new ArrayList<>();
        }
        return rankings.stream()
                .skip(1)
                .reduce(
                        new ArrayList<>(rankings.getFirst()),
                        (interseccion, listaSiguiente) -> {
                            interseccion.retainAll(listaSiguiente);
                            return interseccion;
                        }
                );
    }

    public List<Necesidad> obtenerUnionSinDuplicados(List<List<Necesidad>> rankings) {
        return rankings.stream()
                .flatMap(List::stream)
                .distinct()
                .collect(Collectors.toList());
    }
}