package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.events.dto.CambioEstadoDonacionEvent;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.*;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.*;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IDonacionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class EstadosLogisticaIntegrationTest {
    @Autowired IDonacionService service;
    @Autowired IDonacionRepository donaciones;
    @Autowired ISubCategoriaRepository subcategorias;
    @Autowired IEventoProcesadoRepository procesados;
    @Autowired IRegistroDonacionRepository registros;
    @Autowired IEventoPublicadoRepository publicaciones;
    @Test void persisteHistorialYNoDuplicaNiRetrocedePorReentregas() {
        var d = new Donacion(); d.setDescripcion("Prueba aislada flujo 5");
        d.setSubCategoria(subcategorias.findAll().getFirst());
        d.setEstado(EstadoDonacion.ASIGNACION_REALIZADA);
        d.setFechaCreacion(LocalDateTime.now()); d.setFechaUltimaModificacion(LocalDateTime.now());
        donaciones.saveAndFlush(d);
        var registro = new RegistroDonacion("Prueba aislada estados");
        registro.setFechaCreacion(LocalDateTime.now()); registro.setFechaUltimaModificacion(LocalDateTime.now());
        registro.getDonaciones().add(d); registros.saveAndFlush(registro);
        var lista = new CambioEstadoDonacionEvent(UUID.randomUUID(), null, d.getId(), EstadoDonacion.LISTA_PARA_ENTREGAR);
        var traslado = new CambioEstadoDonacionEvent(UUID.randomUUID(), null, d.getId(), EstadoDonacion.EN_TRASLADO);
        service.nuevoEstado(lista); service.nuevoEstado(lista); service.nuevoEstado(traslado);
        service.nuevoEstado(new CambioEstadoDonacionEvent(UUID.randomUUID(), null, d.getId(), EstadoDonacion.LISTA_PARA_ENTREGAR));
        assertEquals(EstadoDonacion.EN_TRASLADO, donaciones.findById(d.getId()).orElseThrow().getEstado());
        assertEquals(2, d.getHistorialEstados().size());
        assertEquals("LOGISTICA_SERVICE", d.getHistorialEstados().getFirst().getUsuarioResponsable());
        assertTrue(procesados.existsByEventId(lista.eventId()));
        assertTrue(publicaciones.findTop50ByPendienteTrueOrderByFechaPublicacionAsc().stream()
                .anyMatch(p -> p.getPayload().contains("EN_TRASLADO")));
    }
}
