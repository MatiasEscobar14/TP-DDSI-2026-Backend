package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.NoRecibidaDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.VolverPendienteDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.services.interfaces.IEntregaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
@RestController
@RequestMapping("/logistica-service/entregas")
@RequiredArgsConstructor
public class EntregaController {

  private final IEntregaService service;

  @GetMapping
  @PreAuthorize("hasAnyRole('ADMIN') or hasAuthority('SEGUIR_ENTREGAS_MAPA')")
  public List<EntregaDTO> obtenerTodas() {
    return service.obtenerTodas();
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN') or hasAuthority('SEGUIR_ENTREGAS_MAPA')")
  public EntregaDTO obtenerPorId(@PathVariable String id) { // Cambiado a String
    return service.obtenerPorId(id);
  }

  @PutMapping(value = "/{id}/confirmar-recepcion", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @PreAuthorize("hasAuthority('CONFIRMAR_RECEPCION_DONACION')")
  public EntregaDTO confirmarRecepcion(
          @PathVariable String id, // Cambiado a String
          @RequestParam("fotos") List<MultipartFile> fotos,
          @RequestParam String usuarioResponsable
  ) {
    return service.confirmarRecepcion(id, fotos, usuarioResponsable);
  }

  @PutMapping("/{id}/no-recibida")
  @PreAuthorize("hasAuthority('CONFIRMAR_RECEPCION_DONACION')")
  public EntregaDTO marcarNoRecibida(@PathVariable String id, @Valid @RequestBody NoRecibidaDTO dto) { // Cambiado a String
    return service.marcarNoRecibida(id, dto);
  }

  @PutMapping("/{id}/volver-pendiente")
  @PreAuthorize("hasRole('ADMIN')")
  public EntregaDTO volverAPendiente(@PathVariable String id, @Valid @RequestBody VolverPendienteDTO dto) { // Cambiado a String
    return service.volverAPendiente(id, dto);
  }

}