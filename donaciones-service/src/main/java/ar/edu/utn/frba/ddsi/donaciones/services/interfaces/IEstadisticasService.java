package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.output.ActividadMensualDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.EstadisticasDTO;

import java.util.List;

public interface IEstadisticasService {
  EstadisticasDTO obtenerEstadisticas();
  List<ActividadMensualDTO> obtenerActividadMensual(int meses);
}