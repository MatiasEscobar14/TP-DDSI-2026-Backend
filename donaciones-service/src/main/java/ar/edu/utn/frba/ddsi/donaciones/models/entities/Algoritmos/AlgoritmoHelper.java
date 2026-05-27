package ar.edu.utn.frba.ddsi.donaciones.models.entities.Algoritmos;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Necesidad;

import java.util.List;
import java.util.stream.Collectors;

public class AlgoritmoHelper {
    public static List<Necesidad> obtenerNecesidadesCandidatas(Donacion donacion, List<EntidadBeneficiaria> entidades) {
        return entidades.stream()
                .flatMap(entidad -> entidad.getNecesidades().stream())
                .filter(necesidad -> !necesidad.getCompletada() &&
                        necesidad.getSubCategoria().getNombre()
                                .equalsIgnoreCase(donacion.getSubCategoria().getNombre()))
                .collect(Collectors.toList());
    }
}