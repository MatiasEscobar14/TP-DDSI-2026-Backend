package ar.edu.utn.frba.ddsi.incentivos.models.entities.mision;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Insignia;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@DiscriminatorValue("donaciones_exitosas")
public class DonacionesExitosas extends Mision {
    @Getter @Setter
    private int rachaActual;

    public DonacionesExitosas() {
        setNombre("Donaciones Exitosas");
        setCantidadNecesaria(5);
    }

    @Override
    public void procesarDonacion(Donacion donacion) {
        if(!donacion.getEntregadaExitosamente()){
            return;
        }
        this.rachaActual ++;

        if(getCompletada() == misionCompletada()){
            setFechaDeCompletada(LocalDateTime.now());
        }
    }

    @Override
    public Boolean misionCompletada() {
        return rachaActual >= getCantidadNecesaria();
    }

    @Override
    public int distanciaAlObjetivo() {
        return getCantidadNecesaria() - rachaActual;
    }

    @Override
    public Insignia otorgarInsignia() {
        return new Insignia("Donaciones Exitosas",
                "Insigna otorgada por completar la mision 'Donaciones Exitosas'");
    }
}
