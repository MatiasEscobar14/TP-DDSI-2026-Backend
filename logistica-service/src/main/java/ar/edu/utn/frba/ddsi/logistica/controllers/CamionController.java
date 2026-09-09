package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.CamionCreateDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.CamionDTO;

import ar.edu.utn.frba.ddsi.logistica.services.impl.CamionService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/logistica-service/camiones")
@RequiredArgsConstructor
public class CamionController {

    private final CamionService camionService;

    @GetMapping
    public List<CamionDTO> obtenerTodos() {
        return camionService.obtenerTodos();
    }

    @GetMapping("/{id}")
    public CamionDTO obtenerPorId(@PathVariable String id) { // Cambiado a String
        return camionService.obtenerPorId(id);
    }

    @PostMapping
    public CamionDTO crear(@RequestBody CamionCreateDTO input) {
        return camionService.crear(input);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable String id) { // Cambiado a String
        camionService.eliminar(id);
    }
}