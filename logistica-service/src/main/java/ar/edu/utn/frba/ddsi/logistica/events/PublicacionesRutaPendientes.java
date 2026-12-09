package ar.edu.utn.frba.ddsi.logistica.events;

import ar.edu.utn.frba.ddsi.logistica.events.dto.*;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.*;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.*;
import ar.edu.utn.frba.ddsi.logistica.services.impl.ExclusionPlanificacion;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/** Reintenta las publicaciones derivadas de rutas persistidas usando los contratos y el exchange existentes. */
@Component
@RequiredArgsConstructor
@Slf4j
public class PublicacionesRutaPendientes {
    private final IRutaRepository rutas;
    private final IEntregaRepository entregas;
    private final ICamionRepository camiones;
    private final LogisticaEventPublisher publisher;
    private final ExclusionPlanificacion exclusion;
    private final MongoTemplate mongo;

    @Scheduled(fixedDelayString = "${logistica.eventos.reintento-ms:5000}")
    public void reintentar() {
        for (Ruta ruta : rutas.findAll()) {
            if (ruta.getPlanificacionId() == null && ruta.getNotificacionInicio() == null) continue; // Rutas previas: no recrear eventos históricos.
            try { exclusion.ejecutar("planificacion", () -> { publicar(rutas.findById(ruta.getId()).orElseThrow()); return null; }); }
            catch (RuntimeException ex) { log.warn("Ruta {} conserva publicaciones pendientes: {}", ruta.getId(), ex.getClass().getSimpleName()); }
        }
    }

    public void publicar(Ruta ruta) {
        // Completar escrituras locales si el proceso cayó después de persistir el inicio de la ruta.
        if (Boolean.TRUE.equals(ruta.getEnCurso())) {
            Camion camion = camiones.findById(ruta.getCamionAsignado().getId()).orElseThrow();
            if (camion.getEstado() == ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoCamion.ASIGNADO) {
                camion.iniciarRecorrido(ruta.getId()); camiones.save(camion);
            }
            for (String id : ruta.getEntregaIds()) {
                Entrega entrega = entregas.findById(id).orElseThrow();
                if (entrega.getEstado() == EstadoEntrega.ASIGNADA && ruta.getId().equals(entrega.getRutaId())) {
                    entrega.iniciarTraslado(camion, ruta.getConductorResponsable()); entregas.save(entrega);
                }
            }
        }
        if (ruta.getNotificacionInicio() != null && !ruta.getPublicacionesConfirmadas().contains("inicio")) {
            publisher.publicarInicioConfirmado(ruta.getNotificacionInicio());
            confirmar(ruta, "inicio");
        }
    }
    private void confirmar(Ruta ruta, String clave) {
        mongo.updateFirst(Query.query(Criteria.where("_id").is(ruta.getId())),
                new Update().addToSet("publicacionesConfirmadas", clave), Ruta.class);
        ruta.getPublicacionesConfirmadas().add(clave);
    }
}
