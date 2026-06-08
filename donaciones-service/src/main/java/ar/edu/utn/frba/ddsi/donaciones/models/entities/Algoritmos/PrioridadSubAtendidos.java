package ar.edu.utn.frba.ddsi.donaciones.models.entities.Algoritmos;

import ar.edu.utn.frba.ddsi.donaciones.config.MatchmakingProperties;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Necesidad;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class PrioridadSubAtendidos implements IAlgoritmo {

    // 🟢 Cambiado a MatchmakingProperties
    private final MatchmakingProperties propiedades;

    // 🟢 El constructor ahora recibe el objeto de configuración unificado
    public PrioridadSubAtendidos(MatchmakingProperties propiedades) {
        this.propiedades = propiedades;
    }

    @Override
    public List<Necesidad> rankearDonacion(Donacion donacion, List<EntidadBeneficiaria> entidades){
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

        // 🟢 Accedemos a través de la jerarquía correcta
        return 1.0 / (cantDonacionesTrimestre + this.propiedades.getSubatendidos().getAlpha());
    }
}
