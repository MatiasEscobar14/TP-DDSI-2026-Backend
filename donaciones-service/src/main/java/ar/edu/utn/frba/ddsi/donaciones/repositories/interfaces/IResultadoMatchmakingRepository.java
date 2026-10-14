package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Matchmaking.ResultadoMatchmaking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IResultadoMatchmakingRepository extends JpaRepository<ResultadoMatchmaking,Long> {
    Optional<ResultadoMatchmaking> findFirstByIdDonacionOrderByIdDesc(Long idDonacion);
}