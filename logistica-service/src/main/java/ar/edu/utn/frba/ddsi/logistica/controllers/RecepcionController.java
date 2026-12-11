package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.logistica.dtos.output.RecepcionDTO;
import ar.edu.utn.frba.ddsi.logistica.services.interfaces.IEntregaService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Recepciones confirmadas y sus fotos: son públicas, se muestran en el listado de donaciones sin login
@RestController
@RequestMapping("/logistica-service/recepciones")
@RequiredArgsConstructor
public class RecepcionController {

  // Una página del listado no pide más que esto; evita consultas arbitrariamente grandes
  private static final int MAXIMO_DONACIONES = 200;

  private final IEntregaService service;

  @GetMapping
  public List<RecepcionDTO> obtener(@RequestParam List<Long> idsDonacion) {
    if (idsDonacion.size() > MAXIMO_DONACIONES) {
      throw new IllegalArgumentException("Se pueden consultar hasta " + MAXIMO_DONACIONES + " donaciones por vez");
    }
    return service.obtenerRecepciones(idsDonacion);
  }

  @GetMapping("/{idDonacion}/fotos/{indice}")
  public ResponseEntity<Resource> obtenerFoto(@PathVariable Long idDonacion, @PathVariable int indice) {
    Resource foto = service.obtenerFotoDeRecepcion(idDonacion, indice);
    MediaType tipo = MediaTypeFactory.getMediaType(foto).orElse(MediaType.APPLICATION_OCTET_STREAM);
    return ResponseEntity.ok().contentType(tipo).body(foto);
  }
}
