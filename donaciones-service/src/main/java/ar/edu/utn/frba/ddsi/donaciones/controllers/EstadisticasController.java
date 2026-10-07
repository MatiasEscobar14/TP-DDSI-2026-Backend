package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.output.EstadisticasDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IEstadisticasService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/donaciones-service/estadisticas")
@RequiredArgsConstructor
public class EstadisticasController {

  private final IEstadisticasService service;

  @GetMapping
  public EstadisticasDTO obtenerEstadisticas() {
    return service.obtenerEstadisticas();
  }
}