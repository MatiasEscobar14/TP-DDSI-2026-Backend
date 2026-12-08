package ar.edu.utn.frba.ddsi.logistica.seeders;

import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.*;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoCamion;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.*;
import com.mongodb.client.MongoDatabase;
import org.junit.jupiter.api.Test;
import org.springframework.context.SmartLifecycle;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.data.mongodb.core.MongoTemplate;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DataSeederTest {
    private final ICamionRepository camiones = mock(ICamionRepository.class);
    private final IEntregaRepository entregas = mock(IEntregaRepository.class);
    private final IRutaRepository rutas = mock(IRutaRepository.class);
    private final IDepositoRepository depositos = mock(IDepositoRepository.class);
    private final MongoTemplate mongo = mock(MongoTemplate.class);
    private final MongoDatabase db = mock(MongoDatabase.class);
    private final AtomicBoolean disponible = new AtomicBoolean();

    private AnnotationConfigApplicationContext contexto(String nombre) {
        when(mongo.getDb()).thenReturn(db); when(db.getName()).thenReturn(nombre);
        var context = new AnnotationConfigApplicationContext();
        context.registerBean(DataSeeder.class, () -> new DataSeeder(camiones, entregas, rutas, depositos, mongo));
        context.registerBean("disponibilidad", SmartLifecycle.class, () -> new SmartLifecycle() {
            public void start() { disponible.set(true); }
            public void stop() { disponible.set(false); }
            public boolean isRunning() { return disponible.get(); }
        });
        return context;
    }
    @Test void eliminaYCargaAntesDeHabilitarElServicioConReferenciasCoherentes() {
        when(camiones.save(any())).thenAnswer(i -> { Camion c = i.getArgument(0); if (c.getId() == null) c.setId("c1"); assertFalse(disponible.get()); return c; });
        when(entregas.save(any())).thenAnswer(i -> { Entrega e = i.getArgument(0); e.setId("e1"); assertFalse(disponible.get()); return e; });
        when(rutas.save(any())).thenAnswer(i -> { Ruta r = i.getArgument(0); r.setId("r1"); assertFalse(disponible.get()); return r; });
        try (var context = contexto("logistica_db")) {
            context.refresh();
            assertTrue(disponible.get());
            var orden = inOrder(db, depositos, camiones);
            orden.verify(db).getName(); orden.verify(db).drop(); orden.verify(depositos).save(any()); orden.verify(camiones, times(4)).save(any());
            var camion = org.mockito.ArgumentCaptor.forClass(Camion.class);
            verify(camiones, times(4)).save(camion.capture());
            var libres = camion.getAllValues().stream().filter(c -> c.getCodigo().startsWith("F5-")).toList();
            assertEquals(2, libres.size());
            assertEquals(java.util.Set.of("chofer@donatrack.test", "chofer2@donatrack.test"),
                    libres.stream().map(Camion::getConductor).collect(java.util.stream.Collectors.toSet()));
            libres.forEach(c -> {
                assertTrue(c.isDisponibleParaPlanificacion());
                assertNull(c.getRutaAsignadaId()); assertNull(c.getPlanificacionId());
                assertEquals(1000.0, c.getCapacidadCarga()); assertEquals(10.0, c.getCapacidadVolumen());
            });
            var deposito = org.mockito.ArgumentCaptor.forClass(Deposito.class);
            verify(depositos, times(1)).save(deposito.capture());
            assertEquals("Medrano 951", deposito.getValue().getUbicacion().getDireccion());
            assertEquals("-34.59860", deposito.getValue().getUbicacion().getLatitud());
            assertEquals("-58.42020", deposito.getValue().getUbicacion().getLongitud());
            var ruta = org.mockito.ArgumentCaptor.forClass(Ruta.class);
            verify(rutas, times(2)).save(ruta.capture());
            var r = ruta.getValue(); var e = r.getEntregas().getFirst(); var c = r.getCamionAsignado();
            assertEquals(java.util.List.of(e.getId()), r.getEntregaIds());
            assertEquals(r.getId(), e.getRutaId()); assertEquals(r.getId(), c.getRutaAsignadaId());
            assertEquals(e.getHistorialEstados().size(), e.getEstadosPublicados());
            assertEquals(EstadoEntrega.ASIGNADA, e.getEstado()); assertEquals(EstadoCamion.ASIGNADO, c.getEstado());
            assertEquals("AA123BB", c.getPatente()); assertEquals(1L, e.getDonacion().getIdDonacion());
            assertEquals("Juan Pérez", e.getDonacion().getDonante().getNombre());
            assertEquals("Hogar San José", e.getDonacion().getEntidadDestino().getRazonSocial());
            assertEquals(-34.59860, c.getUbicacionActual().getLatitud());
        }
    }
    @Test void nuncaEliminaOtraBase() {
        try (var context = contexto("otra_db")) {
            assertThrows(RuntimeException.class, context::refresh);
            verify(db, never()).drop(); verifyNoInteractions(camiones, entregas, rutas, depositos);
            assertFalse(disponible.get());
        }
    }
    @Test void falloDeCargaImpideDisponibilidad() {
        when(depositos.save(any())).thenThrow(new IllegalStateException("Mongo no disponible"));
        try (var context = contexto("logistica_db")) {
            assertThrows(RuntimeException.class, context::refresh);
            verify(db).drop(); verifyNoInteractions(camiones, entregas, rutas);
            assertFalse(disponible.get());
        }
    }
}

