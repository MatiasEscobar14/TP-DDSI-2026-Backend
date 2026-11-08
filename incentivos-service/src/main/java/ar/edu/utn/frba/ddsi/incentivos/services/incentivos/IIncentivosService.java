package ar.edu.utn.frba.ddsi.incentivos.services.incentivos;

import ar.edu.utn.frba.ddsi.incentivos.dto.DonanteResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.insignias.InsigniasResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.metricas.MetricasResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.misiones.MisionesResponse;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.CambioEstadoDonacionEvent;

import java.util.List;

public interface IIncentivosService {
    MetricasResponse obtenerMetricas(long id);
    List<MisionesResponse> obtenerMisiones(long id);
    List<InsigniasResponse> obtenerInsignias(long id);
    void registrarCambioEstadoDonacion(CambioEstadoDonacionEvent event);
    DonanteResponse obtenerDonantePorId(long id);
}
