package ar.edu.utn.frba.ddsi.donaciones.repositories.impl;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Matchmaking.ResultadoMatchmaking;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IResultadoMatchmakingRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class ResultadoMatchmakingRepository implements IResultadoMatchmakingRepository {

    private final List<ResultadoMatchmaking> resultados = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    @Override
    public ResultadoMatchmaking save(ResultadoMatchmaking resultado) {
        // Si es nuevo, le genera un ID secuencial y lo guarda
        if (resultado.getId() == null) {
            resultado.setId(generadorId.siguiente());
            resultados.add(resultado);
            return resultado;
        }

        // Si ya tiene ID pero no existe en la lista, rompe
        if (!existsById(resultado.getId())) {
            throw new ResourceNotFoundException("Resultado de Matchmaking no encontrado");
        }

        resultados.removeIf(r -> r.getId().equals(resultado.getId()));
        resultados.add(resultado);
        return resultado;
    }

    @Override
    public Optional<ResultadoMatchmaking> findById(Long id) {
        return resultados.stream()
                .filter(r -> r.getId().equals(id))
                .findFirst();
    }

    @Override
    public Optional<ResultadoMatchmaking> findByIdDonacion(Long idDonacion) {
        return resultados.stream()
                .filter(r -> r.getIdDonacion().equals(idDonacion))
                .findFirst();
    }

    @Override
    public List<ResultadoMatchmaking> findAll() {
        return new ArrayList<>(resultados);
    }

    @Override
    public boolean existsById(Long id) {
        return resultados.stream()
                .anyMatch(r -> r.getId().equals(id));
    }
}