package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaHumana.PersonaHumanaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaHumana.PersonaHumanaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.PersonaHumanaDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IPersonaHumanaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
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
public class PersonaHumanaController {

  private final IPersonaHumanaService service;

  @GetMapping
  @PreAuthorize("hasRole('ADMIN')")
  public List<PersonaHumanaDTO> obtenerTodas() {
    return service.obtenerTodas();
  }

  @GetMapping("/{id}")
  public PersonaHumanaDTO obtenerPorId(@PathVariable Long id) {
    return service.obtenerPorId(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public PersonaHumanaDTO crear(@Valid @RequestBody PersonaHumanaCreateDTO dto) {
    return service.crear(dto);
  }

  @PatchMapping("/{id}")
  public PersonaHumanaDTO actualizar(@PathVariable Long id, @Valid @RequestBody PersonaHumanaUpdateDTO dto) {
    return service.actualizar(id, dto);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void eliminar(@PathVariable Long id) {
    service.eliminar(id);
  }
}
