package ar.edu.utn.frba.ddsi.donaciones.controllers.impl;

import ar.edu.utn.frba.ddsi.donaciones.controllers.interfaces.IMatchmakingController;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Matchmaking.ResultadoMatchmaking;
import ar.edu.utn.frba.ddsi.donaciones.services.impl.MatchmakingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/donaciones-service/matchmaking")
@RequiredArgsConstructor
public class MatchmakingController implements IMatchmakingController {

    private final MatchmakingService matchmakingService;

    @GetMapping("/donaciones/{id}/resultados")
    public ResponseEntity<ResultadoMatchmaking> obtenerResultados(@PathVariable("id") Long idDonacion) {
        ResultadoMatchmaking resultado = matchmakingService.obtenerMatchmakingParaDonacion(idDonacion);
        return ResponseEntity.ok(resultado);
    }

    @PostMapping("/donaciones/{id}/procesar")
    public ResponseEntity<ResultadoMatchmaking> procesarADemanda(@PathVariable("id") Long idDonacion) {
        try {
            ResultadoMatchmaking resultado = matchmakingService.procesarADemanda(idDonacion);
            return ResponseEntity.ok(resultado);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
