package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.matchmaking.ConfirmarAsignacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.ResultadoMatchmakingDTO;
import ar.edu.utn.frba.ddsi.donaciones.mappers.IMatchmakingMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Matchmaking.ResultadoMatchmaking;
import ar.edu.utn.frba.ddsi.donaciones.security.UsuarioToken;
import ar.edu.utn.frba.ddsi.donaciones.services.impl.MatchmakingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/donaciones-service/matchmaking")
@RequiredArgsConstructor
public class MatchmakingController {

    private final MatchmakingService matchmakingService;
    private final IMatchmakingMapper matchmakingMapper;

    // Sin resultado o sin donación responde 404
    @GetMapping("/donaciones/{id}/resultados")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResultadoMatchmakingDTO> obtenerResultados(@PathVariable("id") Long idDonacion) {
        ResultadoMatchmaking resultado = matchmakingService.obtenerMatchmakingParaDonacion(idDonacion);
        return ResponseEntity.ok(matchmakingMapper.toDTO(resultado));
    }

    // Resultados de varias donaciones en una sola llamada, para que el panel de asignaciones
    // no haga un request por donación. Las que no se procesaron todavía no vienen en la lista.
    @GetMapping("/resultados")
    @PreAuthorize("hasRole('ADMIN')")
    public List<ResultadoMatchmakingDTO> obtenerResultadosDeDonaciones(
            @RequestParam(name = "donaciones", required = false) List<Long> idsDonacion) {
        return matchmakingService.obtenerResultadosParaDonaciones(idsDonacion).stream()
                .map(matchmakingMapper::toDTO)
                .toList();
    }

    @PostMapping("/donaciones/{id}/procesar")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResultadoMatchmakingDTO> procesarADemanda(@PathVariable("id") Long idDonacion) {
        ResultadoMatchmaking resultado = matchmakingService.procesarADemanda(idDonacion);
        return ResponseEntity.ok(matchmakingMapper.toDTO(resultado));
    }

    @PostMapping("/donaciones/{id}/confirmar")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('ASIGNAR_ENTIDAD_A_DONACION')")
    public ResponseEntity<DonacionDTO> confirmarAsignacion(@PathVariable("id") Long idDonacion,
                                                           @Valid @RequestBody ConfirmarAsignacionDTO dto,
                                                           @AuthenticationPrincipal UsuarioToken usuario) {
        DonacionDTO resultado = matchmakingService.confirmarAsignacion(idDonacion, dto.necesidadId(), usuario.username());
        return ResponseEntity.ok(resultado);
    }
}
