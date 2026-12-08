package ar.edu.utn.frba.ddsi.notificaciones.seeders;

import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.INotificacionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Conserva las notificaciones reales; no simula operaciones de otros servicios. */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificacionSeeder implements CommandLineRunner {
    private final INotificacionRepository notificacionRepository;

    @Override
    public void run(String... args) {
        // No existe un contrato de consulta de operaciones históricas para esta precarga.
        // Los consumidores existentes crearán las notificaciones de las acciones demostradas.
        // Tampoco borrar las existentes ni agregar pendientes que el worker enviaría al arrancar.
        log.info("Seeder de Notificaciones: se conservan {} notificaciones; no se simulan envíos",
                notificacionRepository.count());
    }
}
