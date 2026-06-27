package ar.edu.utn.frba.ddsi.logistica.controllers.interfaces;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.CamionCreateDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.CamionDTO;

import org.springframework.web.bind.annotation.*;

import java.util.List;

public interface ILogisticaController {
    @PostMapping
    CamionDTO crearCamion(@RequestBody CamionCreateDTO input);

    @GetMapping
    List<CamionDTO> listarCamiones();

    @DeleteMapping("/{id}")
    void eliminarCamion(@PathVariable Long id);
}
