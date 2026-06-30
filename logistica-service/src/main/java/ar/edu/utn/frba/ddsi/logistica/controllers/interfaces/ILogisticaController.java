package ar.edu.utn.frba.ddsi.logistica.controllers.interfaces;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.CamionCreateDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.UbicacionInputDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.CamionDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

public interface ILogisticaController {
    @PostMapping
    CamionDTO crearCamion(@RequestBody CamionCreateDTO input);

    @GetMapping
    List<CamionDTO> listarCamiones();

    @DeleteMapping("/{id}")
    void eliminarCamion(@PathVariable Long id);

    @PostMapping("/{camionId}/ubicacion")
    ResponseEntity<Void> recibirUbicacion(@Valid @RequestBody UbicacionInputDTO ubicacion,
                                          @PathVariable Long camionId);
}
