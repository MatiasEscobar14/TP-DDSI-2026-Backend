package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.incentivos.dto.DonacionRequest;
import ar.edu.utn.frba.ddsi.incentivos.dto.InsigniasResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.MetricasResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.MisionesResponse;

import java.util.List;

public interface IIncentivosController {
    MetricasResponse obtenerMetricas(long id);
    List<MisionesResponse> obtenerMisiones(long id);
    List<InsigniasResponse> obtenerInsignias(long id);
    void registrarDonacion(DonacionRequest donacionRequest);
}
