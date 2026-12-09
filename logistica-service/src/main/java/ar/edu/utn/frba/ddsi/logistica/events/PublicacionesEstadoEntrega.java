package ar.edu.utn.frba.ddsi.logistica.events;

import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IEntregaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component @RequiredArgsConstructor @Slf4j
public class PublicacionesEstadoEntrega {
    private final IEntregaRepository entregas;
    private final LogisticaEventPublisher publisher;
    private final MongoTemplate mongo;
    @Scheduled(fixedDelayString = "${logistica.eventos.reintento-ms:5000}")
    public void publicarPendientes() {
        for (Entrega entrega : entregas.findAll()) {
            if (entrega.getDonacion() == null) continue;
            try {
                int desde = entrega.getEstadosPublicados() == null ? 0 : entrega.getEstadosPublicados();
                for (int i = desde; i < entrega.getHistorialEstados().size(); i++) {
                    publisher.publicarCambioConfirmado(EstadoEntregaEventMapper.desde(entrega, i));
                    mongo.updateFirst(Query.query(Criteria.where("_id").is(entrega.getId())),
                            new Update().max("estadosPublicados", i + 1), Entrega.class);
                }
            } catch (RuntimeException ex) {
                log.debug("Entrega {} conserva estados pendientes de publicación", entrega.getId(), ex);
            }
        }
    }
}
