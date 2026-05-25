package ar.edu.utn.frba.ddsi.incentivos.models.entities.mision;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Insignia;
import lombok.Getter;

import java.time.LocalDate;

@Getter
public class Racha implements Mision {
    private Boolean completada;
    private int cantidadDeMesesConsecutivosNecesarios;
    private int ultimoAnio;
    private int ultimoMes;
    private int rachaActual;

    public Racha(Integer cantidadDeMesesConsecutivosNecesarios){
        this.completada = false;
        this.cantidadDeMesesConsecutivosNecesarios = cantidadDeMesesConsecutivosNecesarios;
        this.ultimoAnio = 0;
        this.ultimoMes = 0;
        this.rachaActual = 0;
    }

    @Override
    public void procesarDonacion(Donacion donacion) {

        int mesDonacion = donacion.getFechaDeDonacion().getMonthValue();
        int anioDonacion = donacion.getFechaDeDonacion().getYear();

        boolean esMesConsecutivo = mesDonacion == ultimoMes + 1;
        boolean esCambioDeAnio = ultimoMes == 12
                && mesDonacion == 1
                && anioDonacion == ultimoAnio + 1;

        if(rachaActual == 0 || esMesConsecutivo || esCambioDeAnio) {
            rachaActual++;
        }   else {
                rachaActual = 1;
            }

        ultimoMes = mesDonacion;
        ultimoAnio = anioDonacion;

        completada = misionCompletada();
    }

    @Override
    public Boolean misionCompletada() {
        return rachaActual >= cantidadDeMesesConsecutivosNecesarios;
    }

    @Override
    public Integer distanciaAlObjetivo() {
        return cantidadDeMesesConsecutivosNecesarios - rachaActual;
    }

    @Override
    public Insignia otorgarInsignia() {
        return new Insignia("Racha", LocalDate.now(),
                "Insigna otorgada por completar la mision 'Racha'");
    }
}
