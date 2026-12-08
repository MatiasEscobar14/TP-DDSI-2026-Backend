package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionParaPlanificacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.impl.DonacionesPlanificacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class DonacionesPlanificacionController {
    private final DonacionesPlanificacionService service;
    public record MedidasDTO(Double pesoTotalKg, Double volumenTotalM3) {}

    @GetMapping("/donaciones-service/interno/donaciones/pendientes-planificacion")
    @PreAuthorize("hasAuthority('PLANIFICACION_INTERNA')")
    public List<DonacionParaPlanificacionDTO> pendientes() { return service.pendientes(); }

    @GetMapping("/donaciones-service/admin/donaciones/pendientes-planificacion")
    @PreAuthorize("hasRole('ADMIN')")
    public List<ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionPendienteLogisticaDTO> pendientesAdministracion() {
        return service.pendientesAdministracion();
    }

    @PutMapping("/donaciones-service/donaciones/{id}/medidas-logisticas")
    @PreAuthorize("hasRole('ADMIN')")
    public void medir(@PathVariable Long id, @RequestBody MedidasDTO dto) {
        service.registrarMedidas(id, dto.pesoTotalKg(), dto.volumenTotalM3());
    }
}
