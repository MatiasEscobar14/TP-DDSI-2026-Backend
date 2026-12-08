package ar.edu.utn.frba.ddsi.incentivos.events;

import ar.edu.utn.frba.ddsi.incentivos.client.donaciones.IDonacionesClient;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.input.*;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.*;
import ar.edu.utn.frba.ddsi.incentivos.mappers.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.progreso.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.progresoCategoria.*;
import ar.edu.utn.frba.ddsi.incentivos.repositories.donante.IDonanteRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.donaciones.*;
import ar.edu.utn.frba.ddsi.incentivos.repositories.eventos.*;
import ar.edu.utn.frba.ddsi.incentivos.repositories.misiones.IMisionesRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.subcategorias.ISubcategoriasRepository;
import ar.edu.utn.frba.ddsi.incentivos.services.incentivos.IncentivosService;
import ar.edu.utn.frba.ddsi.incentivos.services.analitica.RankingService;
import jakarta.persistence.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.*;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.jpa.*;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import java.time.*;
import java.util.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(PersistenciaLogrosJpaTest.Config.class)
@TestPropertySource(properties = {"incentivos.exchange.eventos=test", "incentivos.routing-keys.cumplimiento-mision=mision",
        "incentivos.routing-keys.cambio-categoria=categoria", "incentivos.routing-keys.logistica-cambio-estado=logistica"})
class PersistenciaLogrosJpaTest {
    @Configuration
    @EnableTransactionManagement(proxyTargetClass = true)
    @EnableJpaRepositories("ar.edu.utn.frba.ddsi.incentivos.repositories")
    @Import({IncentivosService.class, IncentivosEventListener.class, IncentivosEventPublisher.class,
            BienMapperImpl.class, DonacionMapperImpl.class, RegistroDonacionMapperImpl.class})
    static class Config {
        @Bean LocalContainerEntityManagerFactoryBean entityManagerFactory() {
            var f = new LocalContainerEntityManagerFactoryBean();
            f.setDataSource(new org.springframework.jdbc.datasource.SingleConnectionDataSource("jdbc:h2:mem:logros;MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", "", true));
            f.setPackagesToScan("ar.edu.utn.frba.ddsi.incentivos.models", "ar.edu.utn.frba.ddsi.incentivos.events");
            f.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
            f.setJpaPropertyMap(Map.of("hibernate.hbm2ddl.auto", "create-drop", "hibernate.show_sql", "false"));
            return f;
        }
        @Bean JpaTransactionManager transactionManager(EntityManagerFactory f) { return new JpaTransactionManager(f); }
        @Bean TransactionTemplate transactionTemplate(JpaTransactionManager tm) { return new TransactionTemplate(tm); }
        @Bean EntityManager em(EntityManagerFactory f) { return SharedEntityManagerCreator.createSharedEntityManager(f); }
        @Bean IDonacionesClient client() { return mock(IDonacionesClient.class); }
        @Bean RabbitTemplate rabbit() { return mock(RabbitTemplate.class); }
        @Bean RankingService ranking() { return mock(RankingService.class); }
    }
    @Autowired EntityManager em;
    @Autowired TransactionTemplate tx;
    @Autowired IncentivosService service;
    @Autowired IDonacionesClient client;
    @Autowired IDonanteRepository donantes;
    @Autowired IRegistroDonacionesRepository registros;
    @Autowired ISubcategoriasRepository subcategorias;
    @Autowired IEventosProcesadosRepository eventos;
    @Autowired IDonacionesRepository donaciones;
    @Autowired IMisionesRepository misiones;
    @Autowired RegistroDonacionMapper mapper;
    @Autowired RankingService ranking;
    @Autowired ApplicationEventPublisher publisher;
    private long id;

    @BeforeEach void preparar() {
        id = System.nanoTime();
        tx.executeWithoutResult(status -> {
            var racha = new Mision(null, "Racha " + id, TipoMision.RACHA, 2, 1, "Constante", "Dos meses");
            var siguiente = new Mision(null, "Habil " + id, TipoMision.HABIL_DONADOR, 10, 1, "Habil", "Cantidad");
            siguiente.setCategoriaDonante("Sostenedor");
            // Catálogo compartido por los tests; no acumular requisitos entre donantes.
            if (misiones.count() == 0) { em.persist(racha); em.persist(siguiente); }
            Donante d = new Donante(id, new Colaborador());
            d.setNombre("Demo");
            d.inicializarMisiones(misiones.findAll());
            ProgresoRacha p = (ProgresoRacha) d.obtenerProgresoMisionActual();
            var anterior = YearMonth.now().minusMonths(1);
            p.setProgresoActual(1); p.setRachaActual(1);
            p.setUltimoMes(anterior.getMonthValue()); p.setUltimoAnio(anterior.getYear());
            em.persist(d);
            Categoria c = new Categoria(id, "Ropa"); em.persist(c);
            em.persist(new Subcategoria(id, "Camisas", c));
        });
        when(client.obtenerRegistroDonacionPorId(id)).thenReturn(new RegistroDonacionInputDTO(id, id,
                List.of(new DonacionInputDTO(id, List.of(new BienInputDTO(id, "Camisa", 1)), id, LocalDateTime.now()))));
    }

    @Test void confirmaRachaInsigniaAscensoYOutboxSinDuplicarEnReentregas() {
        var event = new CambioEstadoDonacionEvent(UUID.randomUUID(), id, null, "EN_DEPOSITO");
        service.registrarCambioEstadoDonacion(event);
        service.registrarCambioEstadoDonacion(event);
        service.registrarCambioEstadoDonacion(new CambioEstadoDonacionEvent(UUID.randomUUID(), id, null, "EN_DEPOSITO"));
        tx.executeWithoutResult(status -> {
            Donante d = donantes.findById(id).orElseThrow();
            assertInstanceOf(Sostenedor.class, d.getProgresoCategoria());
            var completada = d.getProgresosMisiones().stream().filter(ProgresoMision::isCompletada).findFirst().orElseThrow();
            assertTrue(completada.getInsignia().getId() > 0);
            var pendientes = em.createQuery("select l from LogroPendiente l where l.donante.id = :id", LogroPendiente.class)
                    .setParameter("id", id).getResultList();
            assertEquals(2, pendientes.size());
            assertEquals(completada.getInsignia().getId(), pendientes.stream().filter(l -> l.getTipo() == LogroPendiente.Tipo.MISION)
                    .findFirst().orElseThrow().getInsignia().getId());
            assertEquals(1, d.getProgresosMisiones().stream().filter(p -> p.getInsignia() != null).count());
            assertEquals(2, d.getProgresosMisiones().size());
        });
    }

    @Test void falloDespuesDeGuardarLogrosRevierteTodoYPermiteReintento() {
        var evento = new CambioEstadoDonacionEvent(UUID.randomUUID(), id, null, "EN_DEPOSITO");
        var conFallo = new IncentivosService(donantes, registros, subcategorias, e -> {
            publisher.publishEvent(e);
            if (e instanceof CambioCategoriaDomainEvent) throw new IllegalStateException("Fallo al final de la transacción");
        }, eventos, client, mapper, tx, donaciones, misiones, ranking);
        assertThrows(IllegalStateException.class, () -> conFallo.registrarCambioEstadoDonacion(evento));
        tx.executeWithoutResult(status -> {
            Donante d = donantes.findById(id).orElseThrow();
            assertInstanceOf(Colaborador.class, d.getProgresoCategoria());
            assertEquals(1, d.obtenerProgresoMisionActual().getProgresoActual());
            assertNull(d.obtenerProgresoMisionActual().getInsignia());
            assertFalse(registros.existsById(id));
            assertFalse(eventos.existsByEventId(evento.eventId()));
            assertEquals(0L, em.createQuery("select count(l) from LogroPendiente l where l.donante.id = :id", Long.class)
                    .setParameter("id", id).getSingleResult());
        });
        service.registrarCambioEstadoDonacion(evento);
        assertTrue(eventos.existsByEventId(evento.eventId()));
    }
}


