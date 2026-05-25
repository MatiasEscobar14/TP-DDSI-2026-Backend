package ar.edu.utn.frba.ddsi.donaciones.models.entities.Algoritmos;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.utils.LevenshteinDistance;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


public class CompatibilidadSemantica implements IAlgoritmo{

    private final Double a1;
    private final Double a2;
    private final Double a3;

    public CompatibilidadSemantica(Double a1, Double a2, Double a3) {
        //TODO
        double suma = a1 + a2 + a3;
        if (Math.abs(suma - 1.0) > 0.0001) {
            throw new IllegalArgumentException("La regla de oro falló: La suma de los pesos debe ser exactamente 1.0");
        }
        this.a1 = a1;
        this.a2 = a2;
        this.a3 = a3;
    }

    @Override
    public List<Necesidad> rankearDonacion(Donacion donacion, List<EntidadBeneficiaria>entidades){
        //TODO
        return  entidades.stream()
                .flatMap(entidad-> entidad.getNecesidades().stream())
                .filter(necesidad -> !necesidad.getCompletada() &&
                        necesidad.getSubCategoria().getNombre()
                                .equalsIgnoreCase(donacion.getSubCategoria().getNombre()))
                .sorted(Comparator.comparingDouble((Necesidad n)-> calcularScoreSemantico(donacion, n))
                        .reversed())
                .collect(Collectors.toList());
    }
    private double calcularScoreSemantico(Donacion donacion, Necesidad necesidad){
        double x1 = calcularVariableSimilitudTextual(donacion,necesidad);
        double x2 = calcularVariableCoberturaVolumen(donacion,necesidad);
        double x3 = calcularVariableTipoNecesidad (necesidad);

        return (this.a1 * Math.pow(x1,2))+ (this.a2 * x2) + (this.a3 * x3);
    }
    private double calcularVariableSimilitudTextual(Donacion donacion, Necesidad necesidad){
        String nombreBien = donacion.getBienes().stream().findFirst()
                .map(Bien::getDescripcion).orElse("");
        String descNecesidad = Objects.requireNonNullElse(necesidad.getDescripcion(),"");
        if(nombreBien.isEmpty() || descNecesidad.isEmpty()){return 0.0;}

        int distancia = LevenshteinDistance.computeLevenshteinDistance(nombreBien,descNecesidad);
        int maxLongitud = Math.max(nombreBien.length(),descNecesidad.length());

        return 1.0 - ((double) distancia/maxLongitud);

    }
    private double calcularVariableCoberturaVolumen(Donacion donacion, Necesidad necesidad){
        int cantDonada = donacion.getBienes().stream().mapToInt(Bien:: getCantidad).sum();
        int cantRequerida =  Objects.requireNonNullElse(necesidad.getCantidadRequerida(),0);

        if (cantRequerida == 0){return 0.0;}

        double R = (double) cantDonada/cantRequerida;

        if(R<=1.0) return R; else return  1.0/R;
    }

    private double calcularVariableTipoNecesidad(Necesidad necesidad){
        if(necesidad.getTipoNecesidad() == TipoNecesidad.EXTRAORDINARIA){
            return 1.0;
        }else if (necesidad.getTipoNecesidad() == TipoNecesidad.RECURRENTE){
            return 0.5;
        }
        return 0.0;
    }

}
