package ar.edu.utn.frba.ddsi.incentivos.models.entities.mision;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Insignia;
import lombok.Getter;

import java.time.LocalDate;

@Getter
public class DonacionesExitosas implements Mision {
    private final String nombre = "Donaciones Exitosas";
    private Boolean completada;
    private int cantidadNecesaria;
    private int rachaActual;

    public DonacionesExitosas(Integer cantidadNecesaria) {
        this.completada = false;
        this.cantidadNecesaria = cantidadNecesaria;
        this.rachaActual = 0;
    }

    @Override
    public void procesarDonacion(Donacion donacion) {
        if(!donacion.getEntregadaExitosamente()){
            return;
        }
        this.rachaActual ++;
        completada = misionCompletada();
    }

    @Override
    public Boolean misionCompletada() {
        return rachaActual >= cantidadNecesaria;
    }

    @Override
    public int distanciaAlObjetivo() {
        return cantidadNecesaria - rachaActual;
    }

    @Override
    public Insignia otorgarInsignia() {
        return new Insignia("Donaciones Exitosas", LocalDate.now(),
                "Insigna otorgada por completar la mision 'Donaciones Exitosas'");
    }
}
