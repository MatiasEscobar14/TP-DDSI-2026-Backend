package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Matchmaking.ResultadoMatchmaking;
import java.util.List;
import java.util.Optional;

public interface IResultadoMatchmakingRepository {
    ResultadoMatchmaking save(ResultadoMatchmaking resultado);
    Optional<ResultadoMatchmaking> findById(Long id);
    Optional<ResultadoMatchmaking> findByIdDonacion(Long idDonacion);
    List<ResultadoMatchmaking> findAll();
    boolean existsById(Long id);
}