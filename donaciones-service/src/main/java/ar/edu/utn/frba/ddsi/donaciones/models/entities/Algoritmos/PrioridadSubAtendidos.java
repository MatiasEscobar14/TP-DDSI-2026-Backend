package ar.edu.utn.frba.ddsi.donaciones.models.entities.Algoritmos;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Necesidad;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class PrioridadSubAtendidos implements IAlgoritmo {
    private final Double alpha;
    public PrioridadSubAtendidos(Double alpha) {
        if (alpha <= 0) {
            throw new IllegalArgumentException("El factor de suavizado alpha debe ser mayor a 0");
        }
        this.alpha = alpha;
    }

    @Override
    public List<Necesidad> rankearDonacion(Donacion donacion, List<EntidadBeneficiaria> entidades){
        //TODO
        List<EntidadBeneficiaria> entidadesOrdenadas = entidades.stream()
                .sorted(Comparator.comparingDouble(this::calcularScoreSubAtendidos).reversed())
                .toList();
        List<Necesidad> necesidadesValidas = AlgoritmoHelper.obtenerNecesidadesCandidatas(donacion, entidades);
        return entidadesOrdenadas.stream()
                .flatMap(entidad -> entidad.getNecesidades().stream())
                .filter(necesidadesValidas::contains)
                .collect(Collectors.toList());
    }

    private double calcularScoreSubAtendidos(EntidadBeneficiaria entidad){
        int cantDonacionesTrimestre = entidad.cantidadDonacionesUltimoTrimestre();

        return 1.0/ (cantDonacionesTrimestre + this.alpha);

    }
}
