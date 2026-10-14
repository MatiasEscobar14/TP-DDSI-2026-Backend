package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.entidadBeneficiaria.EntidadCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.entidadBeneficiaria.EntidadUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.necesidad.NecesidadCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.necesidad.NecesidadUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionFiltroDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.EntidadDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IDonacionService;
import org.springframework.web.bind.annotation.ModelAttribute;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.NecesidadDTO;
import ar.edu.utn.frba.ddsi.donaciones.security.UsuarioToken;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IEntidadBeneficiariaService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.INecesidadService;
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
@RequestMapping("/donaciones-service/entidades-beneficiarias")
@RequiredArgsConstructor
public class EntidadBeneficiariaController {

  private final IEntidadBeneficiariaService entidadService;
  private final INecesidadService necesidadService;
  private final IDonacionService donacionService;

  // ENTIDAD

  @GetMapping
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('VER_ENTIDADES_BENEFICIARIAS')"
      + " or (#usuarioId != null and @propietario.esUsuario(#usuarioId, authentication))")
  public List<EntidadDTO> obtenerTodas(@RequestParam(required = false) Long usuarioId) {
    return entidadService.obtenerTodas(usuarioId);
  }

  @GetMapping("/{idEntidad}")
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('VER_ENTIDADES_BENEFICIARIAS')"
      + " or @propietario.esDeEntidad(#idEntidad, authentication)")
  public EntidadDTO obtenerPorId(@PathVariable Long idEntidad) {
    return entidadService.obtenerPorId(idEntidad);
  }

  @PostMapping
  @PreAuthorize("hasRole('ENTIDAD_BENEFICIARIA')")
  @ResponseStatus(HttpStatus.CREATED)
  public EntidadDTO crear(@Valid @RequestBody EntidadCreateDTO dto, @AuthenticationPrincipal UsuarioToken usuario) {
    return entidadService.crear(dto, usuario.usuarioId());
  }

  @PatchMapping("/{idEntidad}")
  @PreAuthorize("hasRole('ADMIN') or @propietario.esDeEntidad(#idEntidad, authentication)")
  public EntidadDTO actualizar(@PathVariable Long idEntidad, @Valid @RequestBody EntidadUpdateDTO dto) {
    return entidadService.actualizar(idEntidad, dto);
  }

  @DeleteMapping("/{idEntidad}")
  @PreAuthorize("hasRole('ADMIN')")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void eliminar(@PathVariable Long idEntidad) {
    entidadService.eliminar(idEntidad);
  }

  @GetMapping("/{idEntidad}/donaciones")
  @PreAuthorize("hasRole('ADMIN') or (hasAuthority('VER_DONACIONES_ASIGNADAS') and @propietario.esDeEntidad(#idEntidad, authentication))")
  public List<DonacionDTO> obtenerDonaciones(@PathVariable Long idEntidad, @ModelAttribute DonacionFiltroDTO filtro) {
    return donacionService.obtenerDeEntidad(idEntidad, filtro);
  }

  // NECESIDADES

  @PostMapping("/{idEntidad}/necesidades")
  @PreAuthorize("hasRole('ADMIN') or (hasAuthority('REGISTRAR_NECESIDADES') and @propietario.esDeEntidad(#idEntidad, authentication))")
  @ResponseStatus(HttpStatus.CREATED)
  public NecesidadDTO crearNecesidad(@PathVariable Long idEntidad, @Valid @RequestBody NecesidadCreateDTO dto) {
    return necesidadService.crearNecesidad(idEntidad, dto);
  }

  @GetMapping("/{idEntidad}/necesidades")
  @PreAuthorize("hasRole('ADMIN') or (hasAuthority('REGISTRAR_NECESIDADES') and @propietario.esDeEntidad(#idEntidad, authentication))")
  public List<NecesidadDTO> obtenerNecesidades(@PathVariable Long idEntidad) {
    return necesidadService.obtenerPorEntidad(idEntidad);
  }

  @GetMapping("/{idEntidad}/necesidades/{idNecesidad}")
  @PreAuthorize("hasRole('ADMIN') or (hasAuthority('REGISTRAR_NECESIDADES') and @propietario.esDeEntidad(#idEntidad, authentication))")
  public NecesidadDTO obtenerNecesidadPorId(@PathVariable Long idEntidad,@PathVariable Long idNecesidad) {
    return necesidadService.obtenerPorEntidadYId(idEntidad, idNecesidad);
  }

  @PatchMapping("/{idEntidad}/necesidades/{idNecesidad}")
  @PreAuthorize("hasRole('ADMIN') or (hasAuthority('REGISTRAR_NECESIDADES') and @propietario.esDeEntidad(#idEntidad, authentication))")
  public NecesidadDTO actualizarNecesidad(@PathVariable Long idEntidad, @PathVariable Long idNecesidad, @RequestBody NecesidadUpdateDTO dto) {
    return necesidadService.actualizarPorEntidad(idEntidad, idNecesidad, dto);
  }

  @DeleteMapping("/{idEntidad}/necesidades/{idNecesidad}")
  @PreAuthorize("hasRole('ADMIN') or (hasAuthority('REGISTRAR_NECESIDADES') and @propietario.esDeEntidad(#idEntidad, authentication))")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void eliminarNecesidad(@PathVariable Long idEntidad, @PathVariable Long idNecesidad) {
    necesidadService.eliminarPorEntidad(idEntidad, idNecesidad);
  }

}
