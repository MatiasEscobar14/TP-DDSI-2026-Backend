package ar.edu.utn.frba.ddsi.donaciones.seeders;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.*;
import ar.edu.utn.frba.ddsi.donaciones.services.impl.DonacionesPlanificacionService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import java.util.Set;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class Flujo5SeederTest {
    @Autowired Flujo5Seeder seeder;
    @Autowired IDonacionRepository donaciones;
    @Autowired IRegistroDonacionRepository registros;
    @Autowired IEventoPublicadoRepository eventos;
    @Autowired DonacionesPlanificacionService planificacion;
    @Autowired EntityManager em;

    @Test void persisteCincoElegiblesConReferenciasSinDuplicarNiRetrocederElEscenario() {
        em.flush(); em.clear();
        var escenario = donaciones.findAll().stream()
                .filter(d -> d.getDescripcion().startsWith("Flujo 5 -")).toList();
        assertEquals(5, escenario.size());
        var ids = escenario.stream().map(d -> d.getId()).collect(Collectors.toSet());
        var disponibles = planificacion.pendientes().stream().filter(d -> ids.contains(d.id())).toList();
        assertEquals(5, disponibles.size());
        assertEquals(Set.of(2L, 3L), disponibles.stream().map(d -> d.donanteUsuarioId()).collect(Collectors.toSet()));
        assertEquals(Set.of(6L, 7L), disponibles.stream().map(d -> d.entidadAsignada().usuarioId()).collect(Collectors.toSet()));
        disponibles.forEach(d -> {
            assertEquals(d.donanteId() + 1, d.donanteUsuarioId());
            assertNotNull(d.registroDonacionId());
            assertEquals(300.0, d.pesoTotalKg()); assertEquals(2.0, d.volumenTotalM3());
            assertFalse(d.entidadAsignada().contactos().isEmpty());
            assertFalse(d.contactosDonante().isEmpty());
        });
        long cantidad = donaciones.count(), cantidadRegistros = registros.count(), cantidadEventos = eventos.count();
        escenario.getFirst().setEstado(EstadoDonacion.EN_TRASLADO);
        donaciones.saveAndFlush(escenario.getFirst());
        seeder.seed(); em.flush(); em.clear();
        assertEquals(cantidad, donaciones.count()); assertEquals(cantidadRegistros, registros.count());
        assertEquals(cantidadEventos, eventos.count());
        assertEquals(EstadoDonacion.EN_TRASLADO, donaciones.findById(escenario.getFirst().getId()).orElseThrow().getEstado());
    }
}
