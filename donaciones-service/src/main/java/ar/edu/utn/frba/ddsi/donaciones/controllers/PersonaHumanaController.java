package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaHumana.PersonaHumanaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaHumana.PersonaHumanaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionFiltroDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.PersonaHumanaDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IDonacionService;
import org.springframework.web.bind.annotation.ModelAttribute;
import ar.edu.utn.frba.ddsi.donaciones.security.UsuarioToken;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IPersonaHumanaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/donaciones-service/personas-humanas")
@RequiredArgsConstructor
public class PersonaHumanaController {

  private final IPersonaHumanaService service;
  private final IDonacionService donacionService;

  @GetMapping
  @PreAuthorize("hasRole('ADMIN') or (#usuarioId != null and @propietario.esUsuario(#usuarioId, authentication))")
  public List<PersonaHumanaDTO> obtenerTodas(@RequestParam(required = false) Long usuarioId) {
    return service.obtenerTodas(usuarioId);
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN') or @propietario.esPersonaHumana(#id, authentication)")
  public PersonaHumanaDTO obtenerPorId(@PathVariable Long id) {
    return service.obtenerPorId(id);
  }

  @GetMapping("/{id}/donaciones")
  @PreAuthorize("hasRole('ADMIN') or @propietario.esPersonaHumana(#id, authentication)")
  public List<DonacionDTO> obtenerDonaciones(@PathVariable Long id, @ModelAttribute DonacionFiltroDTO filtro) {
    return donacionService.obtenerDePersonaHumana(id, filtro);
  }

  @PostMapping
  @PreAuthorize("hasRole('DONANTE_HUMANO')")
  @ResponseStatus(HttpStatus.CREATED)
  public PersonaHumanaDTO crear(@Valid @RequestBody PersonaHumanaCreateDTO dto,
                                @AuthenticationPrincipal UsuarioToken usuario) {
    return service.crear(dto, usuario.usuarioId());
  }

  @PostMapping("/registro-presencial")
  @PreAuthorize("hasRole('ADMIN') and hasAuthority('REGISTRAR_DONANTES_EN_DEPOSITO')")
  @ResponseStatus(HttpStatus.CREATED)
  public PersonaHumanaDTO registrarPresencialmente(@Valid @RequestBody PersonaHumanaCreateDTO dto) {
    return service.registrarPresencialmente(dto);
  }

  @PatchMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN') or @propietario.esPersonaHumana(#id, authentication)")
  public PersonaHumanaDTO actualizar(@PathVariable Long id, @Valid @RequestBody PersonaHumanaUpdateDTO dto) {
    return service.actualizar(id, dto);
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void eliminar(@PathVariable Long id) {
    service.eliminar(id);
  }
}
