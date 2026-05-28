package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.incentivos.dto.DonanteResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.DonacionRequest;
import ar.edu.utn.frba.ddsi.incentivos.dto.insignias.InsigniasResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.metricas.MetricasResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.misiones.MisionesResponse;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;

import java.util.List;
import java.util.Optional;

public interface IIncentivosController {
    MetricasResponse obtenerMetricas(long id);
    List<MisionesResponse> obtenerMisiones(long id);
    List<InsigniasResponse> obtenerInsignias(long id);
    void registrarDonacion(DonacionRequest donacionRequest);
    DonanteResponse obtenerDonantePorId(long id);
}
