package ar.edu.utn.frba.ddsi.donaciones.controllers.impl;

import ar.edu.utn.frba.ddsi.donaciones.controllers.interfaces.IEntidadBeneficiariaController;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.entidadBeneficiaria.EntidadCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.entidadBeneficiaria.EntidadUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.necesidad.NecesidadCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.EntidadDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.NecesidadDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IEntidadBeneficiariaService;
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
public class EntidadBeneficiariaController implements IEntidadBeneficiariaController {

  private final IEntidadBeneficiariaService service;

  @Override
  @GetMapping
  public List<EntidadDTO> obtenerTodas() {
    return service.obtenerTodas();
  }

  @Override
  @GetMapping("/{id}")
  public EntidadDTO obtenerPorId(@PathVariable Long id) {
    return service.obtenerPorId(id);
  }

  @Override
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public EntidadDTO crear(@Valid @RequestBody EntidadCreateDTO dto) {
    return service.crear(dto);
  }

  @Override
  @PatchMapping("/{id}")
  public EntidadDTO actualizar(@PathVariable Long id, @Valid @RequestBody EntidadUpdateDTO dto) {
    return service.actualizar(id, dto);
  }

  @Override
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void eliminar(@PathVariable Long id) {
    service.eliminar(id);
  }

  @PostMapping("/{id}/necesidades")
  @ResponseStatus(HttpStatus.CREATED)
  public NecesidadDTO crearNecesidad(@PathVariable Long id, @Valid @RequestBody NecesidadCreateDTO dto) {
    return service.crearNecesidad(id, dto);
  }

}
