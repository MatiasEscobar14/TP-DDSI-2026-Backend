package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.logistica.dtos.output.PlanRouteResponseDTO;
import ar.edu.utn.frba.ddsi.logistica.services.impl.ResultadoPlanificacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/logistica-service/planificaciones")
@RequiredArgsConstructor
public class PlanificacionController {
    private final ResultadoPlanificacionService resultadoService;

    @PostMapping("/{requestId}/consultar-resultado")
    @PreAuthorize("hasRole('ADMIN')")
    public PlanRouteResponseDTO consultarResultado(@PathVariable String requestId) {
        return resultadoService.consultarResultado(requestId);
    }
}
