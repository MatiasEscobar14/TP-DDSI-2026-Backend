package ar.edu.utn.frba.ddsi.notificaciones.ratelimit;

import ar.edu.utn.frba.ddsi.common.ratelimit.RateLimitAutoConfiguration;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.tomcat.autoconfigure.servlet.TomcatServletWebServerAutoConfiguration;
import org.springframework.boot.webmvc.autoconfigure.DispatcherServletAutoConfiguration;
import org.springframework.boot.webmvc.autoconfigure.WebMvcAutoConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Verifica que, detrás del front (que manda X-Forwarded-For), cada cliente tiene su propio bucket.
 *
 * No usa MockMvc a propósito: el X-Forwarded-For lo interpreta el RemoteIpValve de Tomcat
 * (lo instala server.forward-headers-strategy=native) y MockMvc no levanta Tomcat, así que
 * el test daría verde aunque faltara la propiedad. Acá se levanta un Tomcat real en un puerto
 * aleatorio, con un contexto mínimo (sin MySQL ni RabbitMQ): Tomcat + Spring MVC + el filtro
 * de common-lib + un endpoint de prueba.
 *
 * server.forward-headers-strategy NO se fija en el test: sale del application.properties real
 * de notificaciones, así que si alguien la borra, este test falla.
 */
@SpringBootTest(
        classes = RateLimitForwardedForTest.AppMinima.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "ratelimit.por-defecto.capacidad=2"
)
class RateLimitForwardedForTest {

    private static final HttpClient CLIENTE = HttpClient.newHttpClient();

    @Value("${local.server.port}")
    int puerto;

    @Test
    void dosXForwardedForDistintosTienenBucketsSeparados() throws Exception {
        // El cliente A gasta su cupo (capacidad 2) y la tercera le da 429
        assertEquals(200, pingDesde(puerto, "203.0.113.10"));
        assertEquals(200, pingDesde(puerto, "203.0.113.10"));
        assertEquals(429, pingDesde(puerto, "203.0.113.10"));

        // El cliente B llega por la misma conexión (misma IP de "proxy": 127.0.0.1),
        // pero con otro X-Forwarded-For: tiene su propio bucket y no queda bloqueado por A
        assertEquals(200, pingDesde(puerto, "198.51.100.20"));
    }

    /**
     * Control: la misma prueba SIN forward-headers. Tomcat ignora el X-Forwarded-For,
     * getRemoteAddr() es siempre 127.0.0.1 (como la IP del contenedor del front en producción)
     * y todos los clientes comparten un único bucket. Es el bug que se corrigió.
     */
    @Nested
    @TestPropertySource(properties = "server.forward-headers-strategy=none")
    class SinForwardHeaders {

        @Value("${local.server.port}")
        int puerto;

        @Test
        void todosLosClientesCompartenElMismoBucket() throws Exception {
            assertEquals(200, pingDesde(puerto, "203.0.113.10"));
            assertEquals(200, pingDesde(puerto, "203.0.113.10"));
            // Otro cliente distinto, pero bloqueado por lo que consumió el primero
            assertEquals(429, pingDesde(puerto, "198.51.100.20"));
        }
    }

    private static int pingDesde(int puerto, String ipCliente) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create("http://localhost:" + puerto + "/ping"))
                .header("X-Forwarded-For", ipCliente)
                .GET()
                .build();
        return CLIENTE.send(req, HttpResponse.BodyHandlers.discarding()).statusCode();
    }

    @Configuration(proxyBeanMethods = false)
    @ImportAutoConfiguration({
            TomcatServletWebServerAutoConfiguration.class,
            DispatcherServletAutoConfiguration.class,
            WebMvcAutoConfiguration.class,
            RateLimitAutoConfiguration.class
    })
    @Import(PingController.class)
    static class AppMinima {
    }

    @RestController
    static class PingController {
        @GetMapping("/ping")
        String ping() {
            return "pong";
        }
    }
}
