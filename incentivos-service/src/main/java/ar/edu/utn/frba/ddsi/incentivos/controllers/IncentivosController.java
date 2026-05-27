package ar.edu.utn.frba.ddsi.incentivos.controllers;


import ar.edu.utn.frba.ddsi.incentivos.dto.DonacionRequest;
import ar.edu.utn.frba.ddsi.incentivos.dto.InsigniasResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.MetricasResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.MisionesResponse;
import ar.edu.utn.frba.ddsi.incentivos.services.IIncentivosService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/incentivos")
public class IncentivosController implements IIncentivosController {
    private IIncentivosService incentivosService;

    public IncentivosController(IIncentivosService incentivosService) {
        this.incentivosService = incentivosService;
    }

    @Override //Endpoint para metricas
    @GetMapping("/donante/{id}/metricas")
    public MetricasResponse obtenerMetricas(@PathVariable long id) {
        return this.incentivosService.obtenerMetricas(id);
    }

    @Override
    @GetMapping("/donante/{id}/misiones")
    public List<MisionesResponse> obtenerMisiones(long id) {
        return this.incentivosService.obtenerMisiones(id);
    }

    @Override
    @GetMapping("/donante/{id}/insignias")
    public List<InsigniasResponse> obtenerInsignias(long id) {
        return this.incentivosService.obtenerInsignias(id);
    }

    @Override
    @PostMapping("/donaciones")
    public void registrarDonacion(@RequestBody DonacionRequest donacionRequest) {
        this.incentivosService.registrarDonacion(donacionRequest);
    }
}
