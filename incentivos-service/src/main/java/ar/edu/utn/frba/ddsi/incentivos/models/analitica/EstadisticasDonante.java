package ar.edu.utn.frba.ddsi.incentivos.models.analitica;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.progreso.ProgresoMision;
import java.util.*;

public record EstadisticasDonante(int totalDonacionesHistoricas, EstadisticasMensuales mensuales,
        Map<String, Integer> donacionesPorMes, int entregasExitosas, int organizacionesAsistidas,
        int misionesCompletadas) {

    public static EstadisticasDonante calcular(Donante donante, Periodo actual) {
        List<Donacion> donaciones = donante.getDonaciones().stream().filter(Objects::nonNull)
                .filter(d -> d.getFechaCreacion() != null && d.getFechaCreacion().isBefore(actual.finExclusivo()))
                .toList();
        Map<String, Integer> evolucion = new TreeMap<>();
        Periodo inicio = donaciones.stream().map(d -> Periodo.de(d.getFechaCreacion().toLocalDate()))
                .min(Periodo::compareTo).orElse(actual.anterior());
        for (Periodo p = inicio; p.compareTo(actual) <= 0; p = p.siguiente()) evolucion.put(p.toString(), 0);
        donaciones.forEach(d -> evolucion.merge(Periodo.de(d.getFechaCreacion().toLocalDate()).toString(), 1, Integer::sum));
        List<Donacion> entregadas = donaciones.stream()
                .filter(d -> Boolean.TRUE.equals(d.getEntregadaExitosamente()) && d.getFechaEntrega() != null
                        && d.getFechaEntrega().isBefore(actual.finExclusivo()))
                .toList();
        int organizaciones = (int) entregadas.stream().map(Donacion::getEntidadBeneficiariaId)
                .filter(Objects::nonNull).distinct().count();
        var mensuales = new EstadisticasMensuales(actual, evolucion.getOrDefault(actual.toString(), 0),
                evolucion.getOrDefault(actual.anterior().toString(), 0));
        return new EstadisticasDonante(donaciones.size(), mensuales,
                Collections.unmodifiableMap(evolucion), entregadas.size(), organizaciones,
                (int) donante.getProgresosMisiones().stream().filter(ProgresoMision::isCompletada).count());
    }
}
