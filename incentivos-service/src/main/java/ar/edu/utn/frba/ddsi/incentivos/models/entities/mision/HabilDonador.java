package ar.edu.utn.frba.ddsi.incentivos.models.entities.mision;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Insignia;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
public class HabilDonador implements Mision {
    private final String nombre = "Habil Donador";
    private Boolean completada;
    private LocalDateTime fechaDeCompletada;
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
        if(completada = misionCompletada()){
            this.fechaDeCompletada = LocalDateTime.now();
        }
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
        return new Insignia("Habil Donador",
                "Insigna otorgada por completar la mision 'Habil Donador'");
    }
}
