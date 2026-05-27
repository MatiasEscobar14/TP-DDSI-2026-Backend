package ar.edu.utn.frba.ddsi.incentivos.models.entities.mision;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Insignia;
import lombok.Getter;

import java.time.LocalDate;

@Getter
public class HabilDonador implements Mision {
    private final String nombre = "Habil Donador";
    private Boolean completada;
    private int cantidadNecesaria;
    private int cantidadDeBienesUltimaDonacion;

    public HabilDonador(Integer cantidadNecesaria) {
        this.cantidadNecesaria = cantidadNecesaria;
        this.completada = false;
        this.cantidadDeBienesUltimaDonacion = 0;
    }

    @Override
    public void procesarDonacion(Donacion donacion) {
        this.cantidadDeBienesUltimaDonacion = donacion.getCantidadDeBienes();
        this.completada = misionCompletada();
    }

    @Override
    public Boolean misionCompletada() {
        return cantidadDeBienesUltimaDonacion >= cantidadNecesaria;
    }

    @Override
    public int distanciaAlObjetivo() {
        return cantidadNecesaria;
    }

    @Override
    public Insignia otorgarInsignia() {
        return new Insignia("Habil Donador", LocalDate.now(),
                "Insigna otorgada por completar la mision 'Habil Donador'");
    }
}
