package ar.edu.utn.frba.ddsi.logistica.services.impl;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.EjecucionPlanificacion;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class EjecutarPlanificacionService {
    private final IEjecucionPlanificacionRepository ejecuciones;
    private final IPlanificacionRutasRepository planes;
    private final GeneradorRutasV2 generador;
    private final ExclusionPlanificacion exclusion;
    public EjecucionPlanificacion solicitar() { return solicitar(List.of(), List.of()); }
    public EjecucionPlanificacion solicitar(List<Long> donacionIds, List<String> camionIds) {
        if (donacionIds == null || camionIds == null || donacionIds.stream().anyMatch(id -> id == null || id <= 0)
                || camionIds.stream().anyMatch(id -> id == null || id.isBlank()))
            throw new IllegalArgumentException("Identificadores inválidos");
        var e = new EjecucionPlanificacion(); e.setId(UUID.randomUUID().toString());
        e.setDonacionIds(List.copyOf(donacionIds)); e.setCamionIds(List.copyOf(camionIds));
        return ejecuciones.save(e);
    }
    public record SolicitudEstado(String requestId, String estado, String error) {}
    public record Estado(EjecucionPlanificacion ejecucion, List<SolicitudEstado> solicitudes) {}
    public Estado consultar(String id) {
        var e = ejecuciones.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return new Estado(e, planes.findByEjecucionId(id).stream()
                .map(p -> new SolicitudEstado(p.getId(), p.getEstado(), p.getUltimoError())).toList());
    }
    @Scheduled(fixedDelayString = "${logistica.planificacion.worker-ms:1000}")
    public void procesarPendientes() {
        for (var pendiente : ejecuciones.findByEstadoOrderByCreadaAsc("PENDIENTE")) {
            try {
                exclusion.ejecutar("planificacion", () -> {
                    var actual = ejecuciones.findById(pendiente.getId()).orElseThrow();
                    if (!"PENDIENTE".equals(actual.getEstado())) return null;
                    actual.setEstado("PROCESANDO"); ejecuciones.save(actual);
                    try { generador.planificar(actual.getId(), actual.getDonacionIds(), actual.getCamionIds());
                        actual.setEstado(planes.findByEjecucionId(actual.getId()).isEmpty() ? "SIN_SOLICITUDES" : "SOLICITADA"); }
                    catch (RuntimeException ex) { actual.setEstado("ERROR"); actual.setError(ex.getClass().getSimpleName() + ": revisar logs y solicitudes"); log.error("Planificación {} fallida", actual.getId(), ex); }
                    ejecuciones.save(actual); return null;
                });
            } catch (ResponseStatusException ocupada) { return; }
        }
    }
}
