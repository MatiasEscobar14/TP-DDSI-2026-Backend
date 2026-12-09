package ar.edu.utn.frba.ddsi.logistica.services.impl;

import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.UUID;
import java.util.function.Supplier;

/** Exclusión entre réplicas. No expira durante una operación lenta: evita dos propietarios. */
@Component
@RequiredArgsConstructor
public class ExclusionPlanificacion {
    private final MongoTemplate mongo;
    public <T> T ejecutar(String recurso, Supplier<T> operacion) {
        String propietario = UUID.randomUUID().toString();
        try { mongo.insert(new Document("_id", recurso).append("propietario", propietario)
                .append("desde", java.util.Date.from(java.time.Instant.now())), "exclusiones_logistica"); }
        catch (DuplicateKeyException ex) { throw new ResponseStatusException(HttpStatus.CONFLICT, "Operación logística en curso: " + recurso); }
        try { return operacion.get(); }
        finally { mongo.remove(Query.query(Criteria.where("_id").is(recurso).and("propietario").is(propietario)), "exclusiones_logistica"); }
    }
}
