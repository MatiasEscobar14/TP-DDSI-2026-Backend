package ar.edu.utn.frba.ddsi.incentivos.models.entities.mision;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Insignia;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter @Setter
@Entity
@DiscriminatorValue("racha")
public class Racha extends Mision {
    private int ultimoAnio = 0;
    private int ultimoMes = 0;
    private int rachaActual = 0;

    public Racha(){
        setNombre("Racha");
        setCantidadNecesaria(3);
    }

    @Override
    public void procesarDonacion(Donacion donacion) {

        int mesDonacion = donacion.getFechaCreacion().getMonthValue();
        int anioDonacion = donacion.getFechaCreacion().getYear();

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
        return new Insignia("Racha",
                "Insigna otorgada por completar la mision 'Racha'");
    }
}
