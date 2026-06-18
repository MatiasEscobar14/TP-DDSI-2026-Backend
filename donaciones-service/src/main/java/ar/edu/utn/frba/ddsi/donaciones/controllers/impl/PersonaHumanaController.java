package ar.edu.utn.frba.ddsi.donaciones.controllers.impl;

import ar.edu.utn.frba.ddsi.donaciones.controllers.interfaces.IPersonaHumanaController;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaHumana.PersonaHumanaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaHumana.PersonaHumanaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.PersonaHumanaDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IPersonaHumanaService;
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
@RequestMapping("/donaciones-service/personas-humanas")
@RequiredArgsConstructor
public class PersonaHumanaController implements IPersonaHumanaController {

  private final IPersonaHumanaService service;

  @Override
  @GetMapping
  public List<PersonaHumanaDTO> obtenerTodas() {
    return service.obtenerTodas();
  }

  @Override
  @GetMapping("/{id}")
  public PersonaHumanaDTO obtenerPorId(@PathVariable Long id) {
    return service.obtenerPorId(id);
  }

  @Override
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public PersonaHumanaDTO crear(@Valid @RequestBody PersonaHumanaCreateDTO dto) {
    return service.crear(dto);
  }

  @Override
  @PatchMapping("/{id}")
  public PersonaHumanaDTO actualizar(@PathVariable Long id, @Valid @RequestBody PersonaHumanaUpdateDTO dto) {
    return service.actualizar(id, dto);
  }

  @Override
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void eliminar(@PathVariable Long id) {
    service.eliminar(id);
  }
}
