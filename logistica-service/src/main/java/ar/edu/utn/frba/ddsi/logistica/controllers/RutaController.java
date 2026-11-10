package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.IniciarRutaDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.RutaDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Ruta;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IRutaRepository;
import ar.edu.utn.frba.ddsi.logistica.services.interfaces.IRutaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
@RestController
@RequestMapping("/logistica-service/rutas")
@RequiredArgsConstructor
public class RutaController {

  private final IRutaService service;

  @GetMapping
  @PreAuthorize("hasAuthority('SEGUIR_ENTREGAS_MAPA') or hasAuthority('INICIAR_RUTA')")
  public List<RutaDTO> obtenerTodas() {
    return service.obtenerTodas();
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAuthority('SEGUIR_ENTREGAS_MAPA') or hasAuthority('INICIAR_RUTA')")
  public RutaDTO obtenerPorId(@PathVariable String id) {
    return service.obtenerPorId(id);
  }

  @PostMapping("/{id}/iniciar")
  @PreAuthorize("hasAuthority('INICIAR_RUTA')")
  public RutaDTO iniciarRuta(@PathVariable String id, @RequestBody @Valid IniciarRutaDTO dto) {
    return service.iniciarRuta(id, dto);
  }
}