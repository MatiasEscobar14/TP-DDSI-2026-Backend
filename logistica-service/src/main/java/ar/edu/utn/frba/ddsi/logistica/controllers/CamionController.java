package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.CamionCreateDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.CamionDTO;

import ar.edu.utn.frba.ddsi.logistica.services.impl.CamionService;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/logistica-service/camiones")
@RequiredArgsConstructor
public class CamionController {

    private final CamionService camionService;
    private final ar.edu.utn.frba.ddsi.logistica.services.impl.ExclusionPlanificacion exclusion;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN') or hasAuthority('SEGUIR_ENTREGAS_MAPA')")
    public List<CamionDTO> obtenerTodos() {
        return camionService.obtenerTodos();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN') or hasAuthority('SEGUIR_ENTREGAS_MAPA')")
    public CamionDTO obtenerPorId(@PathVariable String id) {
        return camionService.obtenerPorId(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ADMINISTRAR_CAMIONES')")
    public CamionDTO crear(@RequestBody CamionCreateDTO input) {
        return camionService.crear(input);
    }

    @PostMapping("/{id}/regreso-deposito")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ADMINISTRAR_CAMIONES')")
    public CamionDTO registrarRegresoAlDeposito(@PathVariable String id) {
        return exclusion.ejecutar("planificacion", () -> camionService.registrarRegresoAlDeposito(id));
    }

    public record ConductorDTO(String usuarioResponsable) {}
    @PutMapping("/{id}/conductor")
    @PreAuthorize("hasRole('ADMIN')")
    public CamionDTO asignarConductor(@PathVariable String id, @RequestBody ConductorDTO dto) {
        return exclusion.ejecutar("planificacion", () -> camionService.asignarConductor(id, dto.usuarioResponsable()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ADMINISTRAR_CAMIONES')")
    public CamionDTO modificar(@PathVariable String id, @RequestBody CamionCreateDTO input) {
        return exclusion.ejecutar("planificacion", () -> camionService.modificar(id, input));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ADMINISTRAR_CAMIONES')")
    public void eliminarPost(@PathVariable("id") String id) {
        exclusion.ejecutar("planificacion", () -> { camionService.eliminarPorIdOPatente(id); return null; });
    }
}