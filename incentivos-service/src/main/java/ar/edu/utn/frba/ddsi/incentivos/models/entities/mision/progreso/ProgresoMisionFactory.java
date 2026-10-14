package ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.progreso;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ProgresoMisionFactory {

    public ProgresoMision crear(
            Donante donante,
            Mision mision) {

        ProgresoMision progreso = switch (mision.getTipo()) {
            case RACHA -> new ProgresoRacha();
            case COMPLETITUD -> new ProgresoCompletitud();
            case HABIL_DONADOR -> new ProgresoHabilDonador();
            case DONACIONES_EXITOSAS ->
                    new ProgresoDonacionesExitosas();
        };

        progreso.setDonante(donante);
        progreso.setMision(mision);
        progreso.setFechaInicio(LocalDateTime.now());

        return progreso;
    }
}
