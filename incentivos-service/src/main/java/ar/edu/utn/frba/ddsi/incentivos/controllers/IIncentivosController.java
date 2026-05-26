package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.incentivos.dto.DonacionRequest;
import ar.edu.utn.frba.ddsi.incentivos.dto.InsigniasResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.MetricasResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.MisionesResponse;

public interface IIncentivosController {
    MetricasResponse obtenerMetricas(long id);
    MisionesResponse obtenerMisiones(long id);
    InsigniasResponse obtenerInsignias(long id);
    void registrarDonacion(DonacionRequest donacionRequest);
}
