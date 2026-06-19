package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.entidadBeneficiaria.EntidadCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.entidadBeneficiaria.EntidadUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.necesidad.NecesidadCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.necesidad.NecesidadUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.EntidadDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.NecesidadDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IEntidadBeneficiariaService;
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
@RequestMapping("/donaciones-service/entidades-beneficiarias")
@RequiredArgsConstructor
public class EntidadBeneficiariaController {

  private final IEntidadBeneficiariaService entidadService;
  private final INecesidadService necesidadService;

  // ENTIDAD

  @GetMapping
  public List<EntidadDTO> obtenerTodas() {
    return entidadService.obtenerTodas();
  }

  @GetMapping("/{idEntidad}")
  public EntidadDTO obtenerPorId(@PathVariable Long idEntidad) {
    return entidadService.obtenerPorId(idEntidad);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public EntidadDTO crear(@Valid @RequestBody EntidadCreateDTO dto) {
    return entidadService.crear(dto);
  }

  @PatchMapping("/{idEntidad}")
  public EntidadDTO actualizar(@PathVariable Long idEntidad, @Valid @RequestBody EntidadUpdateDTO dto) {
    return entidadService.actualizar(idEntidad, dto);
  }

  @DeleteMapping("/{idEntidad}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void eliminar(@PathVariable Long idEntidad) {
    entidadService.eliminar(idEntidad);
  }

  // NECESIDADES

  @PostMapping("/{idEntidad}/necesidades")
  @ResponseStatus(HttpStatus.CREATED)
  public NecesidadDTO crearNecesidad(@PathVariable Long idEntidad, @Valid @RequestBody NecesidadCreateDTO dto) {
    return necesidadService.crearNecesidad(idEntidad, dto);
  }

  @GetMapping("/{idEntidad}/necesidades")
  public List<NecesidadDTO> obtenerNecesidades(@PathVariable Long idEntidad) {
    return necesidadService.obtenerPorEntidad(idEntidad);
  }

  @GetMapping("/{idEntidad}/necesidades/{idNecesidad}")
  public NecesidadDTO obtenerNecesidadPorId(@PathVariable Long idEntidad,@PathVariable Long idNecesidad) {
    return necesidadService.obtenerPorEntidadYId(idEntidad, idNecesidad);
  }

  @PatchMapping("/{idEntidad}/necesidades/{idNecesidad}")
  public NecesidadDTO actualizarNecesidad(@PathVariable Long idEntidad, @PathVariable Long idNecesidad, @RequestBody NecesidadUpdateDTO dto) {
    return necesidadService.actualizarPorEntidad(idEntidad, idNecesidad, dto);
  }

  @DeleteMapping("/{idEntidad}/necesidades/{idNecesidad}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void eliminarNecesidad(@PathVariable Long idEntidad, @PathVariable Long idNecesidad) {
    necesidadService.eliminarPorEntidad(idEntidad, idNecesidad);
  }

}
