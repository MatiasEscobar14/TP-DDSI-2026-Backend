package ar.edu.utn.frba.ddsi.logistica.dtos.output;
import java.util.List;
public record SolicitudPlanificacionDTO(String requestId, String ejecucionId, String estado, boolean finalizada,
        String error, List<String> rutaIds, List<DonacionResultado> donacionesAsignadas,
        List<DonacionResultado> donacionesPendientes) {
    public record DonacionResultado(String idEntrega, Long idDonacion) {}
}
