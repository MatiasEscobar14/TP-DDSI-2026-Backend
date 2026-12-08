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
    private final ar.edu.utn.frba.ddsi.logistica.services.impl.EjecutarPlanificacionService ejecucion;
    private final ar.edu.utn.frba.ddsi.logistica.services.impl.ExclusionPlanificacion exclusion;

    public record AlcanceDTO(java.util.List<Long> donacionIds, java.util.List<String> camionIds) {}

    @PostMapping("/ejecutar")
    @PreAuthorize("hasRole('ADMIN')")
    public org.springframework.http.ResponseEntity<?> ejecutar(@RequestBody(required = false) AlcanceDTO alcance) {
        var trabajo = alcance == null ? ejecucion.solicitar() : ejecucion.solicitar(
                alcance.donacionIds() == null ? java.util.List.of() : alcance.donacionIds(),
                alcance.camionIds() == null ? java.util.List.of() : alcance.camionIds());
        return org.springframework.http.ResponseEntity.accepted()
                .location(java.net.URI.create("/logistica-service/planificaciones/ejecuciones/" + trabajo.getId())).body(trabajo);
    }

    @GetMapping("/ejecuciones/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ar.edu.utn.frba.ddsi.logistica.services.impl.EjecutarPlanificacionService.Estado estado(@PathVariable String id) {
        return ejecucion.consultar(id);
    }

    @PostMapping("/{requestId}/consultar-resultado")
    @PreAuthorize("hasRole('ADMIN')")
    public PlanRouteResponseDTO consultarResultado(@PathVariable String requestId) {
        return exclusion.ejecutar("planificacion", () -> resultadoService.consultarResultado(requestId));
    }
}
