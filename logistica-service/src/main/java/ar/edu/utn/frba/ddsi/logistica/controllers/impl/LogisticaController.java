package ar.edu.utn.frba.ddsi.logistica.controllers.impl;

import ar.edu.utn.frba.ddsi.logistica.controllers.interfaces.ILogisticaController;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.UbicacionInputDTO;
import ar.edu.utn.frba.ddsi.logistica.services.impl.LogisticaService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/logistica")
public class LogisticaController implements ILogisticaController {

    private final LogisticaService logisticaService;

    public LogisticaController(LogisticaService logisticaService) {
        this.logisticaService = logisticaService;
    }

    @Override
    public ResponseEntity<Void> recibirUbicacion(@Valid @RequestBody UbicacionInputDTO ubicacion,
                                                 @PathVariable String camionId) { // Cambiado a String
        logisticaService.recibirUbicacion(camionId, ubicacion);
        return ResponseEntity.accepted().build();
    }
}
