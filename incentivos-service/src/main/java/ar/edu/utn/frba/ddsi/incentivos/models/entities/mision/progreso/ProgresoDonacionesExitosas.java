package ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.progreso;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Insignia;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.RegistroDonacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;


@Getter @Setter
@NoArgsConstructor
@Entity
@DiscriminatorValue("DONACIONES_EXITOSAS")
public class ProgresoDonacionesExitosas extends ProgresoMision {

    @Override
    public void procesarDonacion(
            RegistroDonacion registroDonacion,
            Donacion donacionEntregada) {

        if (isCompletada()
                || donacionEntregada == null
                || !Boolean.TRUE.equals(donacionEntregada.getEntregadaExitosamente())) {
            return;
        }

        actualizarProgreso(getProgresoActual() + 1);
    }

}

