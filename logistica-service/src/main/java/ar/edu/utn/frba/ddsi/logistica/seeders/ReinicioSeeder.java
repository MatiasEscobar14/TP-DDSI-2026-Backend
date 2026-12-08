package ar.edu.utn.frba.ddsi.logistica.seeders;

import com.mongodb.ConnectionString;
import com.mongodb.client.MongoClients;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;

/** Reinicia logistica_db solo al recrear el contenedor Mongo de la demo. */
@Configuration(proxyBeanMethods = false)
public class ReinicioSeeder {
    private static final Logger LOG = LoggerFactory.getLogger(ReinicioSeeder.class);
    private static final String BASE = "logistica_db";
    private static final String COLECCION = "__demo_arranque";
    private static volatile String instanciaPreparada;

    @Bean
    public static BeanFactoryPostProcessor prepararBaseDemo(Environment env) {
        return beanFactory -> preparar(env);
    }

    private static ConnectionString destino(Environment env) {
        String uri = env.getProperty("spring.mongodb.uri", env.getProperty("spring.data.mongodb.uri", ""));
        if (uri.isBlank()) return null;
        var destino = new ConnectionString(uri);
        if (!BASE.equals(destino.getDatabase()) || destino.getHosts().size() != 1
                || !destino.getHosts().getFirst().equalsIgnoreCase("mongo:27017")) return null;
        return destino;
    }

    private static String instancia(com.mongodb.client.MongoClient cliente) {
        String nombre = cliente.getDatabase("admin").runCommand(new Document("serverStatus", 1)).getString("host");
        if (nombre == null || nombre.isBlank()) throw new IllegalStateException("No se pudo identificar MongoDB");
        return nombre;
    }

    private static void preparar(Environment env) {
        var destino = destino(env);
        if (destino == null) return;
        try (var cliente = MongoClients.create(destino)) {
            String actual = instancia(cliente);
            var db = cliente.getDatabase(BASE);
            var anterior = db.getCollection(COLECCION).find(new Document("_id", "demo")).first();
            if (anterior == null || !actual.equals(anterior.getString("instancia"))) {
                LOG.info("Reinicializando base de demostracion {}", BASE);
                db.drop();
            } else {
                LOG.info("Se conserva {}: misma instancia de MongoDB", BASE);
            }
            instanciaPreparada = actual;
        }
    }

    @EventListener(ApplicationReadyEvent.class)
    public void marcarCargaCompleta(ApplicationReadyEvent event) {
        var destino = destino(event.getApplicationContext().getEnvironment());
        if (destino == null || instanciaPreparada == null) return;
        try (var cliente = MongoClients.create(destino)) {
            if (!instanciaPreparada.equals(instancia(cliente))) throw new IllegalStateException("MongoDB cambio durante la carga de demo");
            cliente.getDatabase(BASE).getCollection(COLECCION).replaceOne(new Document("_id", "demo"),
                    new Document("_id", "demo").append("instancia", instanciaPreparada),
                    new com.mongodb.client.model.ReplaceOptions().upsert(true));
            LOG.info("Inicializacion de demostracion finalizada: {}", BASE);
        }
    }
}
