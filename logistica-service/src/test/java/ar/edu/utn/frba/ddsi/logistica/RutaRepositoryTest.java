package ar.edu.utn.frba.ddsi.logistica;

import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.ICamionRepository;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IRutaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
@SpringBootTest
class RutaRepositoryTest {

    private static final String TEST_DB = "flujo5_test_" + java.util.UUID.randomUUID().toString().replace("-", "");
    @org.springframework.test.context.DynamicPropertySource
    static void baseAislada(org.springframework.test.context.DynamicPropertyRegistry registry) {
        registry.add("spring.mongodb.uri", () -> "mongodb://localhost:27017/" + TEST_DB + "?serverSelectionTimeoutMS=3000");
        registry.add("spring.data.mongodb.uri", () -> "mongodb://localhost:27017/" + TEST_DB + "?serverSelectionTimeoutMS=3000");
        registry.add("logistica.planificacion.cron", () -> "-");
    }
    @org.springframework.test.context.bean.override.mockito.MockitoBean
    private ar.edu.utn.frba.ddsi.logistica.services.impl.EjecutarPlanificacionService ejecuciones;
    @org.springframework.test.context.bean.override.mockito.MockitoBean
    private ar.edu.utn.frba.ddsi.logistica.events.PublicacionesRutaPendientes publicaciones;

    @Autowired
    private IRutaRepository rutaRepository;

    @Autowired
    private ICamionRepository camionRepository;

    private Camion camionDePrueba;

    @BeforeEach
    void setUp() {
        rutaRepository.deleteAll();
        camionRepository.deleteAll();

        camionDePrueba = new Camion();
        camionDePrueba.setPatente("AA123BB");
        camionDePrueba.setCodigo("CAM-001");
        camionDePrueba.setCapacidadCarga(5000.0);
        camionRepository.save(camionDePrueba);
    }

    @Test
    @DisplayName("Debe persistir una Ruta con Entregas embebidas y recuperar correctamente")
    void debePersistirYBuscarRutaPorId() {
        Entrega entrega1 = new Entrega();

        Ruta nuevaRuta = new Ruta(camionDePrueba);
        nuevaRuta.setEntregas(new ArrayList<>(List.of(entrega1)));
        nuevaRuta.setFechaPlanificacion(LocalDateTime.now());
        nuevaRuta.setEnCurso(false);

        Ruta rutaGuardada = rutaRepository.save(nuevaRuta);
        String rutaId = rutaGuardada.getId();

        Optional<Ruta> rutaRecuperada = rutaRepository.findById(rutaId);

        assertThat(rutaRecuperada).isPresent();
        assertThat(rutaRecuperada.get().getCamionAsignado().getPatente()).isEqualTo("AA123BB");
        assertThat(rutaRecuperada.get().getEntregas()).hasSize(1);
        assertThat(rutaRecuperada.get().getEntregas().getFirst().getEstado()).isEqualTo(EstadoEntrega.PENDIENTE);
    }

    @Test
    @DisplayName("Debe actualizar el estado embebido de las entregas al iniciar la ruta")
    void debeActualizarEstadoEmbebidoEnMongo() {
        Entrega entrega = new Entrega();

        Ruta ruta = new Ruta(camionDePrueba);
        ruta.setEntregas(new ArrayList<>(List.of(entrega)));

        Ruta rutaGuardada = rutaRepository.save(ruta);
        String rutaId = rutaGuardada.getId();


        Ruta rutaAIniciar = rutaRepository.findById(rutaId).orElseThrow();
        rutaAIniciar.iniciarRuta("Matias");
        rutaRepository.save(rutaAIniciar);

        Ruta rutaActualizada = rutaRepository.findById(rutaId).orElseThrow();
        assertThat(rutaActualizada.getEnCurso()).isTrue();
        assertThat(rutaActualizada.getEntregas().getFirst().getEstado()).isEqualTo(EstadoEntrega.EN_TRASLADO);
    }
}