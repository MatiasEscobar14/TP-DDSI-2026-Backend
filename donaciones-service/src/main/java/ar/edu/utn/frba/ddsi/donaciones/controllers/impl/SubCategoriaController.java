package ar.edu.utn.frba.ddsi.donaciones.controllers.impl;

import ar.edu.utn.frba.ddsi.donaciones.controllers.interfaces.ISubCategoriaController;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.subcategoria.SubCategoriaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.subcategoria.SubCategoriaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.SubCategoriaDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.ISubCategoriaService;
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
@RequestMapping("/donaciones-service/subcategorias")
@RequiredArgsConstructor
public class SubCategoriaController implements ISubCategoriaController {

  private final ISubCategoriaService service;

  @Override
  @GetMapping
  public List<SubCategoriaDTO> obtenerTodas() {
    return service.obtenerTodas();
  }

  @Override
  @GetMapping("/{id}")
  public SubCategoriaDTO obtenerPorId(@PathVariable Long id) {
    return service.obtenerPorId(id);
  }

  @Override
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public SubCategoriaDTO crear(@Valid @RequestBody SubCategoriaCreateDTO dto) {
    return service.crear(dto);
  }

  @Override
  @PutMapping("/{id}")
  public SubCategoriaDTO actualizar(@PathVariable Long id, @Valid @RequestBody SubCategoriaUpdateDTO dto) {
    return service.actualizar(id, dto);
  }

  @Override
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void eliminar(@PathVariable Long id) {
    service.eliminar(id);
  }
}
