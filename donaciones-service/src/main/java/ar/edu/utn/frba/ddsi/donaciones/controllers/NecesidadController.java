package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.output.ReinicioPeriodosDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.INecesidadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/donaciones-service/necesidades")
@RequiredArgsConstructor
public class NecesidadController {

  private final INecesidadService necesidadService;

  // Ejecucion a demanda del reinicio de periodos que corre de forma programada por el cronjob
  @PostMapping("/reinicio-periodos")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<ReinicioPeriodosDTO> reiniciarPeriodos() {
    int reiniciadas = necesidadService.reiniciarNecesidadesRecurrentesVencidas();
    return ResponseEntity.ok(new ReinicioPeriodosDTO(reiniciadas));
  }
}
