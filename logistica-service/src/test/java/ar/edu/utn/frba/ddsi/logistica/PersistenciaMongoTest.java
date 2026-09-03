package ar.edu.utn.frba.ddsi.logistica;

import ar.edu.utn.frba.ddsi.logistica.DataMongoTest;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.ICamionRepository;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IRutaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;


import static org.assertj.core.api.Assertions.assertThat;

@DataMongoTest
public class PersistenciaMongoTest {

    @Autowired
    private ICamionRepository camionRepository;

    @Autowired
    private IRutaRepository rutaRepository;

    @Test
    void deberiaGuardarYRecuperarCamionYRutaConEntregas() {
        // 1. Crear y guardar Camión
        Camion camion = new Camion();
        camion.setIdCamion(100L);
        camion.setPatente("AA123BB");
        camion.setCodigo("CAM-001");
        camionRepository.save(camion);

        // 2. Crear Ruta con Entregas embebidas
        Ruta ruta = new Ruta(camion);
        ruta.setIdRuta(500L);

        Entrega entrega = new Entrega();
        entrega.setIdEntrega(1000L);
        ruta.getEntregas().add(entrega);

        rutaRepository.save(ruta);

        // 3. Verificaciones
        assertThat(camionRepository.findById(100L)).isPresent();

        Ruta rutaGuardada = rutaRepository.findById(500L).orElse(null);
        assertThat(rutaGuardada).isNotNull();
        assertThat(rutaGuardada.getEntregas()).hasSize(1);
        assertThat(rutaGuardada.getEntregas().get(0).getIdEntrega()).isEqualTo(1000L);
    }
}
