package ar.edu.utn.frba.ddsi.logistica.models.entites.logistica;
import java.util.List;

/** Estado de consulta calculado desde las solicitudes, sin alterar el worker ni el optimizador. */
public final class ResumenPlanificacion {
    private ResumenPlanificacion() {}
    public static boolean finalizada(PlanificacionRutas solicitud) {
        return "COMPLETADA".equals(solicitud.getEstado()) || "FALLIDA".equals(solicitud.getEstado());
    }
    public static String estado(EjecucionPlanificacion ejecucion, List<PlanificacionRutas> solicitudes) {
        if ("PENDIENTE".equals(ejecucion.getEstado()) || "PROCESANDO".equals(ejecucion.getEstado())) return ejecucion.getEstado();
        if (solicitudes.isEmpty()) return ejecucion.getEstado();
        if (solicitudes.stream().anyMatch(s -> !finalizada(s))) return "EN_PROCESO";
        if ("ERROR".equals(ejecucion.getEstado()) || solicitudes.stream().anyMatch(s -> "FALLIDA".equals(s.getEstado())))
            return "FINALIZADA_CON_ERRORES";
        return "COMPLETADA";
    }
    public static boolean finalizada(String estado) {
        return List.of("COMPLETADA", "FINALIZADA_CON_ERRORES", "SIN_SOLICITUDES", "ERROR").contains(estado);
    }
    public static List<Long> donacionesSinSolicitud(EjecucionPlanificacion ejecucion, List<Long> incluidas) {
        return ejecucion.getDonacionIds().stream().filter(d -> !incluidas.contains(d)).distinct().toList();
    }
    public static List<String> entregasAsignadas(PlanificacionRutas solicitud, List<Ruta> rutas) {
        return rutas.stream().filter(r -> solicitud.getId().equals(r.getPlanificacionId()))
                .flatMap(r -> r.getEntregaIds().stream()).distinct().toList();
    }
    public static List<String> entregasPendientes(PlanificacionRutas solicitud, List<String> asignadas) {
        if (solicitud.getSolicitud() == null || solicitud.getSolicitud().deliveries() == null) return List.of();
        return solicitud.getSolicitud().deliveries().stream().map(d -> d.deliveryCode())
                .filter(id -> !asignadas.contains(id)).toList();
    }
}
