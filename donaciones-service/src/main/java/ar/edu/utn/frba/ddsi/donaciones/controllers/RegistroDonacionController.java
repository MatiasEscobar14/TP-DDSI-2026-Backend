package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.output.RegistroDonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IRegistroDonacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/donaciones-service/registro-donaciones")
@RequiredArgsConstructor
public class RegistroDonacionController {
    private final IRegistroDonacionService registroDonacionService;

    @GetMapping("/{id}")
    public RegistroDonacionDTO obtenerPorId(@PathVariable Long id) {
        return registroDonacionService.obtenerPorId(id);
    }
}
