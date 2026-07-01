package ar.edu.utn.frba.ddsi.logistica.controllers.interfaces;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.UbicacionInputDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

public interface ILogisticaController {

    @PostMapping("/{camionId}/ubicacion")
    ResponseEntity<Void> recibirUbicacion(@Valid @RequestBody UbicacionInputDTO ubicacion,
                                          @PathVariable Long camionId);
}