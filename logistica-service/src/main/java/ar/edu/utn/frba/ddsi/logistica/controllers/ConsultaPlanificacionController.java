package ar.edu.utn.frba.ddsi.logistica.controllers;
import ar.edu.utn.frba.ddsi.logistica.services.impl.ConsultaPlanificacionService;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/logistica-service/planificaciones")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class ConsultaPlanificacionController {
    private final ConsultaPlanificacionService service;
    @GetMapping("/ejecuciones/{id}/detalle")
    public EjecucionPlanificacionDTO ejecucion(@PathVariable String id) { return service.ejecucion(id); }
    @GetMapping("/solicitudes/{requestId}")
    public SolicitudPlanificacionDTO solicitud(@PathVariable String requestId) { return service.solicitud(requestId); }
}
