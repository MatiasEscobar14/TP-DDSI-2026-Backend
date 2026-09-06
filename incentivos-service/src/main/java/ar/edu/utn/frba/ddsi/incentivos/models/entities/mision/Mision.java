package ar.edu.utn.frba.ddsi.incentivos.models.entities.mision;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Insignia;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor
@Entity @Table(name = "misiones")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo")
public abstract class Mision {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "nombre")
    private String nombre;
    @Column(name = "completada")
    private Boolean completada = false;
    @Column(name = "fecha_completada")
    private LocalDateTime fechaDeCompletada;
    @Column(name = "cantidad_necesaria")
    private int cantidadNecesaria;

    public abstract void procesarDonacion(Donacion donacion);
    public abstract Boolean misionCompletada();
    public abstract int distanciaAlObjetivo();
    public abstract Insignia otorgarInsignia();
}
