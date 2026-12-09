package ar.edu.utn.frba.ddsi.donaciones.seeders;

import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IDonacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import static ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion.ASIGNACION_REALIZADA;

/** Cinco donaciones exclusivas del Flujo 5; sin compartir los donantes del Flujo 8. */
@Component
@RequiredArgsConstructor
public class Flujo5Seeder {
    private final IDonacionRepository donaciones;
    private final DonacionSeeder seeder;

    @Transactional
    public void seed() {
        if (donaciones.findAll().stream().anyMatch(d -> d.getDescripcion().startsWith("Flujo 5 -"))) return;
        if (donaciones.count() != 17L)
            throw new IllegalStateException("Flujo 5: se requiere la primera carga coordinada de Donaciones");
        var hoy = DonacionSeeder.hoy();
        seeder.crear(18L, "Flujo 5 - Arroz para entrega 01", 17L, 28L, "Arroz", 300, ASIGNACION_REALIZADA, hoy);
        seeder.crear(19L, "Flujo 5 - Arroz para entrega 02", 18L, 28L, "Arroz", 300, ASIGNACION_REALIZADA, hoy);
        seeder.crear(20L, "Flujo 5 - Arroz para entrega 03", 17L, 28L, "Arroz", 300, ASIGNACION_REALIZADA, hoy);
        seeder.crear(21L, "Flujo 5 - Arroz para entrega 04", 18L, 29L, "Arroz", 300, ASIGNACION_REALIZADA, hoy);
        seeder.crear(22L, "Flujo 5 - Arroz para entrega 05", 17L, 29L, "Arroz", 300, ASIGNACION_REALIZADA, hoy);
    }
}
