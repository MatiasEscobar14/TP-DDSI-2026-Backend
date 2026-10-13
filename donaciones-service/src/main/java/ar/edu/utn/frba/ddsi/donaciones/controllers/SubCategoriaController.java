package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.subcategoria.SubCategoriaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.subcategoria.SubCategoriaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.SubCategoriaDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.ISubCategoriaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/donaciones-service/subcategorias")
@RequiredArgsConstructor
public class SubCategoriaController {

  private final ISubCategoriaService service;

  @GetMapping
  public List<SubCategoriaDTO> obtenerTodas(@RequestParam(required = false) Long categoriaId) {
    return categoriaId != null ? service.obtenerPorCategoria(categoriaId) : service.obtenerTodas();
  }

  @GetMapping("/{id}")
  public SubCategoriaDTO obtenerPorId(@PathVariable Long id) {
    return service.obtenerPorId(id);
  }

  @PostMapping
  @PreAuthorize("hasRole('ADMIN')")
  @ResponseStatus(HttpStatus.CREATED)
  public SubCategoriaDTO crear(@Valid @RequestBody SubCategoriaCreateDTO dto) {
    return service.crear(dto);
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  public SubCategoriaDTO actualizar(@PathVariable Long id, @Valid @RequestBody SubCategoriaUpdateDTO dto) {
    return service.actualizar(id, dto);
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void eliminar(@PathVariable Long id) {
    service.eliminar(id);
  }
}
