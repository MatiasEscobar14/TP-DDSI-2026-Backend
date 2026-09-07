package ar.edu.utn.frba.ddsi.incentivos.models.entities;

import java.time.LocalDate;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@NoArgsConstructor
@Entity
@Table(name = "insignias")
public class Insignia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @Column(name = "nombre", nullable = false)
    private String nombre;
    @Column(name = "fecha_otorgamiento", nullable = false)
    private LocalDate fechaOtorgamiento;
    @Column(name = "descripcion",  nullable = false)
    private String descripcion;
    @Column(name = "visible",  nullable = false)
    private Boolean visible;

    public Insignia(String nombre, String descripcion) {
        this.nombre = nombre;
        this.fechaOtorgamiento = LocalDate.now();
        this.descripcion = descripcion;
    }
}
