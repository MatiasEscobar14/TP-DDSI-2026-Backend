package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.NoRecibidaDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.VolverPendienteDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.services.interfaces.IEntregaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
@RestController
@RequestMapping("/logistica-service/entregas")
@RequiredArgsConstructor
public class EntregaController {

  private final IEntregaService service;

  @GetMapping
  @PreAuthorize("hasAnyRole('ADMIN') or hasAuthority('SEGUIR_ENTREGAS_MAPA')")
  public Page<EntregaDTO> obtenerTodas(
          @PageableDefault(page = 0, size = 10, sort = "id", direction = Sort.Direction.DESC)
          Pageable pageable) {
    return service.obtenerTodas(pageable);
  }
  @GetMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN') or hasAuthority('SEGUIR_ENTREGAS_MAPA')")
  public EntregaDTO obtenerPorId(@PathVariable String id) { // Cambiado a String
    return service.obtenerPorId(id);
  }

  // Fotos de recepción de donacion
  @GetMapping("/{id}/fotos/{indice}")
  @PreAuthorize("hasAnyRole('ADMIN') or hasAuthority('SEGUIR_ENTREGAS_MAPA')")
  public ResponseEntity<Resource> obtenerFoto(@PathVariable String id, @PathVariable int indice) {
    Resource foto = service.obtenerFoto(id, indice);
    MediaType tipo = MediaTypeFactory.getMediaType(foto).orElse(MediaType.APPLICATION_OCTET_STREAM);
    return ResponseEntity.ok().contentType(tipo).body(foto);
  }

  @PutMapping(value = "/{id}/confirmar-recepcion", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @PreAuthorize("hasAuthority('CONFIRMAR_RECEPCION_DONACION')")
  public EntregaDTO confirmarRecepcion(
          @PathVariable String id, 
          @RequestParam("fotos") List<MultipartFile> fotos,
          @RequestParam String usuarioResponsable
  ) {
    return service.confirmarRecepcion(id, fotos, usuarioResponsable);
  }

  @PutMapping("/{id}/no-recibida")
  @PreAuthorize("hasAnyRole('CHOFER') or hasAuthority('CONFIRMAR_RECEPCION_DONACION')")
  public EntregaDTO marcarNoRecibida(@PathVariable String id, @Valid @RequestBody NoRecibidaDTO dto) { // Cambiado a String
    return service.marcarNoRecibida(id, dto);
  }

  @PutMapping("/{id}/volver-pendiente")
  @PreAuthorize("hasRole('ADMIN')")
  public EntregaDTO volverAPendiente(@PathVariable String id, @Valid @RequestBody VolverPendienteDTO dto) { // Cambiado a String
    return service.volverAPendiente(id, dto);
  }
  
}