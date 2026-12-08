package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.client.*;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.*;
import ar.edu.utn.frba.ddsi.logistica.services.impl.PreparadorEntregaPlanificacion;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.http.MediaType;
import java.util.List;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;
import static org.junit.jupiter.api.Assertions.*;

class ContratoPlanificacionHttpTest {
    @Test void consultaInternaAutenticadaSeTransformaEnCargaYContactos() {
        var builder = RestClient.builder(); var server = MockRestServiceServer.bindTo(builder).build();
        var cliente = new DonacionesClient(builder, "http://donaciones.test");
        ReflectionTestUtils.setField(cliente, "internalKey", "secreto-test");
        server.expect(requestTo("http://donaciones.test/donaciones-service/interno/donaciones/pendientes-planificacion"))
            .andExpect(header("X-Service-Key", "secreto-test"))
            .andRespond(withSuccess("""
            [{"id":1,"registroDonacionId":2,"donanteId":3,"donanteUsuarioId":4,
              "nombreDonante":"Donante","estado":"ASIGNACION_REALIZADA",
              "bienes":[{"id":9,"descripcion":"Sillas","unidad":"UNIDAD","cantidad":2}],
              "pesoTotalKg":12.0,"volumenTotalM3":0.8,
              "contactosDonante":[{"medio":"CORREO","contacto":"donante@example.test","predeterminado":true}],
              "entidadAsignada":{"id":5,"usuarioId":6,"razonSocial":"Entidad","latitud":-34.6,"longitud":-58.4,"direccion":"Calle 123",
              "contactos":[{"medio":"CORREO","contacto":"entidad@example.test","predeterminado":true}]}}]
            """, MediaType.APPLICATION_JSON));
        var dto = cliente.obtenerDonacionesAsignadas().getFirst();
        var preparador = new PreparadorEntregaPlanificacion();
        assertEquals(12.0, preparador.mapearADeliveryDTO(dto, "DON-1").WeightKg());
        var local = preparador.mapearADonacion(dto);
        assertEquals(2L, local.getRegistroDonacionId());
        assertEquals(6L, local.getEntidadDestino().getUsuarioId());
        assertEquals("donante@example.test", local.getDonante().getContactos().getFirst().getDetalle());
        server.verify();
    }
    @Test void solicitudExternaConservaContratoYBearer() throws Exception {
        var servidor = com.sun.net.httpserver.HttpServer.create(new java.net.InetSocketAddress("127.0.0.1", 0), 0);
        var cuerpo = new java.util.concurrent.atomic.AtomicReference<String>();
        var auth = new java.util.concurrent.atomic.AtomicReference<String>();
        servidor.createContext("/plan-route", intercambio -> {
            cuerpo.set(new String(intercambio.getRequestBody().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8));
            auth.set(intercambio.getRequestHeaders().getFirst("Authorization"));
            byte[] respuesta = "{\"requestId\":\"p1\",\"status\":\"PENDING\"}".getBytes(java.nio.charset.StandardCharsets.UTF_8);
            intercambio.getResponseHeaders().set("Content-Type", "application/json");
            intercambio.sendResponseHeaders(202, respuesta.length);
            intercambio.getResponseBody().write(respuesta); intercambio.close();
        });
        servidor.start();
        try {
            var cliente = new PlanificadorExternoClient(RestClient.builder(), "http://127.0.0.1:" + servidor.getAddress().getPort() + "/plan-route", "api-key-test");
            var solicitud = new PlanRouteDTO("p1", new TimeWindowDTO("2026-12-04T11:00:00Z", "2026-12-04T21:00:00Z"),
                new WarehouseDTO(-34.6, -58.4, "Deposito 123"), List.of(new DeliveryDTO("DON-1", -34.6, -58.4, "Calle 123", 12.0, 0.8)),
                List.of(new TruckDTO("c1", 100.0, 10.0)));
            assertEquals("PENDING", cliente.solicitar(solicitud).status());
            assertEquals("Bearer api-key-test", auth.get());
            var json = new tools.jackson.databind.ObjectMapper().readTree(cuerpo.get());
            assertEquals(12.0, json.path("deliveries").get(0).path("WeightKg").asDouble());
            assertEquals(100.0, json.path("trucks").get(0).path("weightCapacityKg").asDouble());
        } finally { servidor.stop(0); }
    }
}
