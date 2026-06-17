package ar.edu.utn.frba.ddsi.donaciones.controllers.impl;

import ar.edu.utn.frba.ddsi.donaciones.controllers.interfaces.IPersonaJuridicaController;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaJuridica.PersonaJuridicaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaJuridica.PersonaJuridicaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.PersonaHumanaDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.PersonaJuridicaDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IPersonaJuridicaService;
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
@RequestMapping("/donaciones-service/personas-juridicas")
@RequiredArgsConstructor
public class PersonaJuridicaController implements IPersonaJuridicaController {

  private final IPersonaJuridicaService service;

  @Override
  @GetMapping()
  public List<PersonaJuridicaDTO> obtenerTodas() {
    return service.obtenerTodas();
  }

  @Override
  @GetMapping("/{id}")
  public PersonaJuridicaDTO obtenerPorId(@PathVariable Long id) {
    return service.obtenerPorId(id);
  }

  @Override
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public PersonaJuridicaDTO crear(@Valid @RequestBody PersonaJuridicaCreateDTO dto) {
    return service.crear(dto);
  }

  @Override
  @PutMapping("/{id}")
  public PersonaJuridicaDTO actualizar(@PathVariable Long id, @Valid @RequestBody PersonaJuridicaUpdateDTO dto) {
    return service.actualizar(id, dto);
  }

  @Override
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void eliminar(@PathVariable Long id) {
    service.eliminar(id);
  }
}
