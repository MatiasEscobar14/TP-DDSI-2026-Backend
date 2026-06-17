package ar.edu.utn.frba.ddsi.donaciones.controllers.impl;

import ar.edu.utn.frba.ddsi.donaciones.controllers.interfaces.ICategoriaController;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.categoria.CategoriaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.categoria.CategoriaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.CategoriaDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.ICategoriaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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
public class CategoriaController implements ICategoriaController {

  private final ICategoriaService service;

  @Override
  @GetMapping
  public List<CategoriaDTO> obtenerTodas() {
    return service.obtenerTodas();
  }

  @Override
  @GetMapping("/{id}")
  public CategoriaDTO obtenerPorId(@PathVariable Long id) {
    return service.obtenerPorId(id);
  }

  @Override
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public CategoriaDTO crear(@Valid @RequestBody CategoriaCreateDTO dto) {
    return service.crear(dto);
  }

  @Override
  @PutMapping("/{id}")
  public CategoriaDTO actualizar(@PathVariable Long id, @Valid @RequestBody CategoriaUpdateDTO dto) {
    return service.actualizar(id, dto);
  }

  @Override
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void eliminar(@PathVariable Long id) {
    service.eliminar(id);
  }
}
