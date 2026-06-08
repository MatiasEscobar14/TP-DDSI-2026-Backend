package ar.edu.utn.frba.ddsi.donaciones.models.entities.Algoritmos;

import ar.edu.utn.frba.ddsi.donaciones.config.MatchmakingProperties;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.utils.LevenshteinDistance;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class CompatibilidadSemantica implements IAlgoritmo{


    private final MatchmakingProperties propiedades;

    // 🟢 Inyección limpia de una sola variable por constructor
    public CompatibilidadSemantica(MatchmakingProperties propiedades) {

        this.propiedades = propiedades;
    }

    @Override
    public List<Necesidad> rankearDonacion(Donacion donacion, List<EntidadBeneficiaria>entidades){
        //TODO
        List<Necesidad> candidatas = AlgoritmoHelper.obtenerNecesidadesCandidatas(donacion, entidades);
        return candidatas.stream()
                .sorted(Comparator.comparingDouble((Necesidad n)-> calcularScoreSemantico(donacion, n)).reversed())
                .collect(Collectors.toList());
    }
    private double calcularScoreSemantico(Donacion donacion, Necesidad necesidad){
        double x1 = calcularVariableSimilitudTextual(donacion,necesidad);
        double x2 = calcularVariableCoberturaVolumen(donacion,necesidad);
        double x3 = calcularVariableTipoNecesidad (necesidad);

        return (this.propiedades.getPesos().getA1() * Math.pow(x1,2))+ (this.propiedades.getPesos().getA2() * x2) + (this.propiedades.getPesos().getA3() * x3);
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
