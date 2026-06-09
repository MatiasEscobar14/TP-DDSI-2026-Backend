package ar.edu.utn.frba.ddsi.donaciones.controllers.impl;

import ar.edu.utn.frba.ddsi.donaciones.controllers.interfaces.IMatchmakingController;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.ResultadoMatchmakingDTO;
import ar.edu.utn.frba.ddsi.donaciones.mappers.IMatchmakingMapper;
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
    private final IMatchmakingMapper matchmakingMapper;

    @Override 
    @GetMapping("/donaciones/{id}/resultados")
    public ResponseEntity<ResultadoMatchmakingDTO> obtenerResultados(@PathVariable("id") Long idDonacion) {
        ResultadoMatchmaking resultado = matchmakingService.obtenerMatchmakingParaDonacion(idDonacion);
        return ResponseEntity.ok(matchmakingMapper.toDTO(resultado));
    }

    @Override
    @PostMapping("/donaciones/{id}/procesar")
    public ResponseEntity<ResultadoMatchmakingDTO> procesarADemanda(@PathVariable("id") Long idDonacion) {
        try {
            ResultadoMatchmaking resultado = matchmakingService.procesarADemanda(idDonacion);
            return ResponseEntity.ok(matchmakingMapper.toDTO(resultado));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
