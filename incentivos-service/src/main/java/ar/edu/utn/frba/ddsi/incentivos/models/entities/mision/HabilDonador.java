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
@DiscriminatorValue("habil_donador")
public class HabilDonador extends Mision {
    @Getter @Setter
    private int cantidadDeBienesUltimaDonacion;

    public HabilDonador() {
        setNombre("Habil Donador");
        setCantidadNecesaria(5);
    }

    @Override
    public void procesarDonacion(Donacion donacion) {
        this.cantidadDeBienesUltimaDonacion = donacion.getBienes().size();
        if(getCompletada() == misionCompletada()){
            setFechaDeCompletada(LocalDateTime.now());
        }
    }

    @Override
    public Boolean misionCompletada() {
        return cantidadDeBienesUltimaDonacion >= getCantidadNecesaria();
    }

    @Override
    public int distanciaAlObjetivo() {
        return getCantidadNecesaria();
    }

    @Override
    public Insignia otorgarInsignia() {
        return new Insignia("Habil Donador",
                "Insigna otorgada por completar la mision 'Habil Donador'");
    }
}
