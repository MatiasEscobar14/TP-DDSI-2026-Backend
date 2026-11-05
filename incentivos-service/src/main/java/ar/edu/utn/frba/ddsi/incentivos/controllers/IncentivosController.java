package ar.edu.utn.frba.ddsi.incentivos.controllers;


import ar.edu.utn.frba.ddsi.incentivos.dto.DonanteResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.insignias.InsigniasResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.metricas.MetricasResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.misiones.MisionesResponse;
import ar.edu.utn.frba.ddsi.incentivos.services.incentivos.IIncentivosService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/incentivos")
public class IncentivosController{
    private IIncentivosService incentivosService;

    public IncentivosController(IIncentivosService incentivosService) {
        this.incentivosService = incentivosService;
    }

    //Endpoint para metricas
    @GetMapping("/donante/{id}/metricas")
    public MetricasResponse obtenerMetricas(@PathVariable long id) {
        return this.incentivosService.obtenerMetricas(id);
    }

    @GetMapping("/donante/{id}/misiones")
    @PreAuthorize("hasRole('DONANTE_HUMANO')")
    public List<MisionesResponse> obtenerMisiones(@PathVariable long id) {
        return this.incentivosService.obtenerMisiones(id);
    }

    @GetMapping("/donante/{id}/insignias")
    @PreAuthorize("hasRole('DONANTE_HUMANO')")
    public List<InsigniasResponse> obtenerInsignias(@PathVariable long id) {
        return this.incentivosService.obtenerInsignias(id);
    }

    /* Integrado con el Servicio de Donaciones por Broker

    @PostMapping("/donaciones")
    public void registrarDonacion(@RequestBody DonacionRequest donacionRequest) {
        this.incentivosService.registrarDonacion(donacionRequest);
    }*/

    @GetMapping("/donante/{id}")
    public DonanteResponse obtenerDonantePorId(@PathVariable long id) {
        return this.incentivosService.obtenerDonantePorId(id);
    }

}
