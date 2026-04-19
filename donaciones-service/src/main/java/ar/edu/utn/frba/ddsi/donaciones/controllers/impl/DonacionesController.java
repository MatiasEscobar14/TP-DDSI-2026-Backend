package ar.edu.utn.frba.ddsi.donaciones.controllers.impl;

import ar.edu.utn.frba.ddsi.donaciones.controllers.interfaces.IDonacionesController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/donaciones")
public class DonacionesController implements IDonacionesController {

    @Override
    @GetMapping("/saludar")
    public String saludar() {
        return "Hola desde el servicio de Donaciones.";
    }
}
