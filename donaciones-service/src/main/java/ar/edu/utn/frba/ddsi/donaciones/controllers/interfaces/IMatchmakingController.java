package ar.edu.utn.frba.ddsi.donaciones.controllers.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.output.ResultadoMatchmakingDTO; 
import org.springframework.http.ResponseEntity;

public interface IMatchmakingController {

    ResponseEntity<ResultadoMatchmakingDTO> obtenerResultados(Long idDonacion);

    ResponseEntity<ResultadoMatchmakingDTO> procesarADemanda(Long idDonacion);
}
