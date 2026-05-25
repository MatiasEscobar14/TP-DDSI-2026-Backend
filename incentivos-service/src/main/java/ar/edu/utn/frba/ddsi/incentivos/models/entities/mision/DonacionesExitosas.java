package ar.edu.utn.frba.ddsi.incentivos.models.entities.mision;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Insignia;
import lombok.Getter;

import java.time.LocalDate;

@Getter
public class DonacionesExitosas implements Mision {
    private Boolean completada;
    private Integer cantidadDeDonacionesNecesaria;
    private Integer rachaActual;

    public DonacionesExitosas(Integer cantidadDeDonacionesNecesaria) {
        this.completada = false;
        this.cantidadDeDonacionesNecesaria = cantidadDeDonacionesNecesaria;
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
        return rachaActual >= cantidadDeDonacionesNecesaria;
    }

    @Override
    public Integer distanciaAlObjetivo() {
        return cantidadDeDonacionesNecesaria - rachaActual;
    }

    @Override
    public Insignia otorgarInsignia() {
        return new Insignia("Donaciones Exitosas", LocalDate.now(),
                "Insigna otorgada por completar la mision 'Donaciones Exitosas'");
    }
}
