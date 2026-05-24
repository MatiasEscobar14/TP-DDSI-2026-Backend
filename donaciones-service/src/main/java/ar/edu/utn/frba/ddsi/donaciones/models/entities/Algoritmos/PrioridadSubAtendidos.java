package ar.edu.utn.frba.ddsi.donaciones.models.entities.Algoritmos;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class PrioridadSubAtendidos implements IAlgoritmo {
    @Override
    public List<EntidadBeneficiaria> rankearDonacion(Donacion donacion, List<EntidadBeneficiaria> entidades){
        //TODO
        return entidades.stream()
                .sorted(Comparator.comparingInt(EntidadBeneficiaria::cantidadDonacionesUltimoTrimestre))
                .limit(10).
                collect(Collectors.toList());

    }
}
