package ar.edu.utn.frba.ddsi.donaciones.seeders;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.*;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class NecesidadSeeder {
    private final INecesidadRepository necesidades;
    private final ISubCategoriaRepository subcategorias;
    private final IEntidadBeneficiariaRepository entidades;

    public void seed() {
        // F2 no tiene necesidades iniciales: las crea durante su propia demostración.
        // F4 sólo utiliza Lentejas; se mantiene separado del resto.
        crear(26L, "F4 - Lentejas", "Lentejas", 20, 0, null);
        crear(27L, "F4 - Lentejas alternativa", "Lentejas", 30, 0, null);

        crear(31L, "F7 - Sillas (parcial)", "Sillas", 30, 6, null);
        crear(31L, "F7 - Mesa (satisfecha)", "Mesas", 1, 1, null);
        crear(31L, "F7 - Fideos (recurrente)", "Fideos", 100, 100, 7);
        crear(30L, "F6 - Arroz asignado", "Arroz", 10, 10, null);
        crear(35L, "ERROR3 - Arroz asignado", "Arroz", 10, 10, null);
        crear(36L, "RESILIENCIA - Arroz asignado", "Arroz", 10, 10, null);
        crear(32L, "F8 - Arroz asignado", "Arroz", 31, 31, null);
        crear(33L, "F8B - Camisa asignado", "Camisa", 2, 2, null);
        crear(33L, "F8B - Arroz asignado", "Arroz", 1, 1, null);
        crear(28L, "F5 - Arroz asignado", "Arroz", 900, 900, null);
        crear(29L, "F5B - Arroz asignado", "Arroz", 600, 600, null);
        // Recurrente con el período vencido y cubierta a medias: para mostrar el reinicio de períodos
        crear(UsuariosSeeder.COMEDOR_LOS_PIBES, "Arroz semanal (recurrente)", "Arroz", 10, 5, 7);

    }

    private void crear(long usuarioEntidad, String descripcion, String subNombre,
                       int cantidad, int cubierta, Integer frecuencia) {
        var entidad = entidades.findByUsuarioId(usuarioEntidad).stream().findFirst().orElseThrow();
        if (necesidades.existsByEntidadBeneficiariaIdAndDescripcion(entidad.getId(), descripcion)) return;
        var n = new Necesidad();
        n.setDescripcion(descripcion);
        n.setEntidadBeneficiaria(entidad);
        n.setSubCategoria(subcategorias.findByNombre(subNombre).orElseThrow());
        n.setTipoNecesidad(frecuencia == null ? TipoNecesidad.EXTRAORDINARIA : TipoNecesidad.RECURRENTE);
        n.setFrecuenciaEnDias(frecuencia);
        if (frecuencia != null) n.setFechaInicioPeriodo(DonacionSeeder.hoy().toLocalDate().minusDays(frecuencia));
        n.setCantidadRequerida(cantidad);
        n.registrarCantidadSatisfecha(cubierta);
        necesidades.save(n);
    }
}
