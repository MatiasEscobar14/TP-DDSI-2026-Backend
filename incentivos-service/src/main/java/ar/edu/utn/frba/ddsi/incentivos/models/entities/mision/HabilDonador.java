package ar.edu.utn.frba.ddsi.incentivos.models.entities.mision;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Insignia;
import lombok.Getter;

import java.time.LocalDate;

@Getter
public class HabilDonador implements Mision {
    private Boolean completada;
    private Integer cantidadMinimaBienes;
    private Integer cantidadDeBienesUltimaDonacion;

    public HabilDonador(Integer cantidadMinimaBienes) {
        this.cantidadMinimaBienes = cantidadMinimaBienes;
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
        return cantidadDeBienesUltimaDonacion >= cantidadMinimaBienes;
    }

    @Override
    public Integer distanciaAlObjetivo() {
        return cantidadMinimaBienes;
    }

    @Override
    public Insignia otorgarInsignia() {
        return new Insignia("Habil Donador", LocalDate.now(),
                "Insigna otorgada por completar la mision 'Habil Donador'");
    }
}
