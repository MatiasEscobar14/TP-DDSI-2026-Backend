package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaJuridica.PersonaJuridicaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaJuridica.PersonaJuridicaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.PersonaJuridicaDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IPersonaJuridicaService;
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
@RequestMapping("/donaciones-service/personas-juridicas")
@RequiredArgsConstructor
public class PersonaJuridicaController {

  private final IPersonaJuridicaService service;

  @GetMapping()
  @PreAuthorize("hasRole('ADMIN')")
  public List<PersonaJuridicaDTO> obtenerTodas() {
    return service.obtenerTodas();
  }

  @GetMapping("/{id}")
  public PersonaJuridicaDTO obtenerPorId(@PathVariable Long id) {
    return service.obtenerPorId(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public PersonaJuridicaDTO crear(@Valid @RequestBody PersonaJuridicaCreateDTO dto) {
    return service.crear(dto);
  }

  @PatchMapping("/{id}")
  public PersonaJuridicaDTO actualizar(@PathVariable Long id, @Valid @RequestBody PersonaJuridicaUpdateDTO dto) {
    return service.actualizar(id, dto);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void eliminar(@PathVariable Long id) {
    service.eliminar(id);
  }
}
