package ar.edu.utn.frba.ddsi.logistica.dtos.output;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.EjecucionPlanificacion;
import java.util.List;
public record EjecucionPlanificacionDTO(EjecucionPlanificacion ejecucion, String estadoProcesamiento,
        boolean finalizada, boolean alcanceDonacionesExplicito, List<SolicitudPlanificacionDTO> solicitudes, List<Long> donacionesSinSolicitud) {}
