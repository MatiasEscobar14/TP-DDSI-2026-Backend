package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.categoria.CategoriaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.categoria.CategoriaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.CategoriaDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.ICategoriaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/donaciones-service/categorias")
@RequiredArgsConstructor
@Slf4j
public class CategoriaController{

  private final ICategoriaService service;

  @GetMapping
  public List<CategoriaDTO> obtenerTodas() {
    log.debug("Consulta de categorias recibida");
    return service.obtenerTodas();
  }

  @GetMapping("/{id}")
  public CategoriaDTO obtenerPorId(@PathVariable Long id) {
    return service.obtenerPorId(id);
  }

  @PostMapping
  @PreAuthorize("hasRole('ADMIN')")
  @ResponseStatus(HttpStatus.CREATED)
  public CategoriaDTO crear(@Valid @RequestBody CategoriaCreateDTO dto) {
    return service.crear(dto);
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  public CategoriaDTO actualizar(@PathVariable Long id, @Valid @RequestBody CategoriaUpdateDTO dto) {
    return service.actualizar(id, dto);
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void eliminar(@PathVariable Long id) {
    service.eliminar(id);
  }
}
