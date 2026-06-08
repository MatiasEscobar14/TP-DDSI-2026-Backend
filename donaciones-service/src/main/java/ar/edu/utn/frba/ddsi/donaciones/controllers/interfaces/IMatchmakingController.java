package ar.edu.utn.frba.ddsi.donaciones.controllers.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Matchmaking.ResultadoMatchmaking;
import org.springframework.http.ResponseEntity;

public interface IMatchmakingController {
    ResponseEntity<ResultadoMatchmaking> obtenerResultados(Long idDonacion);
    ResponseEntity<ResultadoMatchmaking> procesarADemanda(Long idDonacion);
}
