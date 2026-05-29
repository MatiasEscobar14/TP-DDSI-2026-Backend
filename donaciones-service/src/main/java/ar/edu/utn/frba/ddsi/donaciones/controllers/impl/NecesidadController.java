package ar.edu.utn.frba.ddsi.donaciones.controllers.impl;

import ar.edu.utn.frba.ddsi.donaciones.controllers.interfaces.INecesidadController;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.necesidad.NecesidadCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.necesidad.NecesidadUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.NecesidadDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.INecesidadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/donaciones-service/necesidades")
@RequiredArgsConstructor
public class NecesidadController implements INecesidadController {

  private final INecesidadService service;

  @Override
  @GetMapping
  public List<NecesidadDTO> obtenerTodas() {
    return service.obtenerTodas();
  }

  @Override
  @GetMapping("/{id}")
  public NecesidadDTO obtenerPorId(@PathVariable Long id) {
    return service.obtenerPorId(id);
  }

  @Override
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public NecesidadDTO crear(@Valid @RequestBody NecesidadCreateDTO dto) {
    return service.crear(dto);
  }

  @Override
  @PatchMapping("/{id}")
  public NecesidadDTO actualizar(@PathVariable Long id, @Valid @RequestBody NecesidadUpdateDTO dto) {
    return service.actualizar(id, dto);
  }

  @Override
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void eliminar(@PathVariable Long id) {
    service.eliminar(id);
  }
}
