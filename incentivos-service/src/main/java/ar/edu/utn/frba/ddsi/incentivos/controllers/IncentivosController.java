package ar.edu.utn.frba.ddsi.incentivos.controllers;


import ar.edu.utn.frba.ddsi.incentivos.dto.DonanteResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.DonacionRequest;
import ar.edu.utn.frba.ddsi.incentivos.dto.insignias.InsigniasResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.metricas.MetricasResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.misiones.MisionesResponse;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import ar.edu.utn.frba.ddsi.incentivos.services.IIncentivosService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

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
    public List<MisionesResponse> obtenerMisiones(@PathVariable long id) {
        return this.incentivosService.obtenerMisiones(id);
    }

    @Override
    @GetMapping("/donante/{id}/insignias")
    public List<InsigniasResponse> obtenerInsignias(@PathVariable long id) {
        return this.incentivosService.obtenerInsignias(id);
    }

    /* Integrado con el Servicio de Donaciones por Broker

    @Override
    @PostMapping("/donaciones")
    public void registrarDonacion(@RequestBody DonacionRequest donacionRequest) {
        this.incentivosService.registrarDonacion(donacionRequest);
    }*/

    @Override
    @GetMapping("/donante/{id}")
    public DonanteResponse obtenerDonantePorId(@PathVariable long id) {
        return this.incentivosService.obtenerDonantePorId(id);
    }

}
