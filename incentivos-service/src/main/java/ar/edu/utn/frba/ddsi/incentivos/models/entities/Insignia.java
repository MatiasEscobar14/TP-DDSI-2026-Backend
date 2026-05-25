package ar.edu.utn.frba.ddsi.incentivos.models.entities;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class Insignia {
    private long id;
    private String nombre;
    private LocalDate fechaOtorgamiento;
    private String descripcion;
    private Boolean visible;

    public Insignia(String nombre, LocalDate fechaOtorgamiento, String descripcion) {
        this.nombre = nombre;
        this.fechaOtorgamiento = fechaOtorgamiento;
        this.descripcion = descripcion;
    }
}
