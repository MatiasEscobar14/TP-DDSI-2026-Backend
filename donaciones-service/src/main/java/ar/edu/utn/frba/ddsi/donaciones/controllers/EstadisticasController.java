package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.output.ActividadMensualDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.EstadisticasDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IEstadisticasService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/donaciones-service/estadisticas")
@RequiredArgsConstructor
public class EstadisticasController {

  private final IEstadisticasService service;

  @GetMapping
  public EstadisticasDTO obtenerEstadisticas() {
    return service.obtenerEstadisticas();
  }

  @GetMapping("/actividad-mensual")
  @PreAuthorize("hasRole('ADMIN')")
  public List<ActividadMensualDTO> obtenerActividadMensual(@RequestParam(defaultValue = "6") int meses) {
    return service.obtenerActividadMensual(meses);
  }
}