package ar.edu.utn.frba.ddsi.logistica.controllers.impl;

import ar.edu.utn.frba.ddsi.logistica.controllers.interfaces.ILogisticaController;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.CamionCreateDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.UbicacionInputDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.CamionDTO;
import ar.edu.utn.frba.ddsi.logistica.services.impl.LogisticaService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/logistica")
public class LogisticaController implements ILogisticaController {
    private final LogisticaService logisticaService;

    public LogisticaController(LogisticaService logisticaService) {
        this.logisticaService = logisticaService;
    }

    @Override
    public CamionDTO crearCamion(CamionCreateDTO input) {
        return logisticaService.registrarCamion(input);
    }

    @Override
    public List<CamionDTO> listarCamiones() {
        return logisticaService.listarCamiones();
    }

    @Override
    public void eliminarCamion(Long id) {
        System.out.println("Intentando eliminar el camión con ID: " + id);
        logisticaService.eliminarCamion(id);
    }

    @Override
    public ResponseEntity<Void> recibirUbicacion(@Valid @RequestBody UbicacionInputDTO ubicacion,
                                                 @PathVariable Long camionId) {
        logisticaService.recibirUbicacion(camionId, ubicacion);
        return ResponseEntity.accepted().build();
    }
}
