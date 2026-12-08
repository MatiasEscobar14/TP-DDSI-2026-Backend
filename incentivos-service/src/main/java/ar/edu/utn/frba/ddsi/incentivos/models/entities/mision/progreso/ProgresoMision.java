package ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.progreso;


import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Insignia;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.RegistroDonacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor
@Entity @Table(name = "progresos_mision")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(
        name = "tipo_progreso",
        discriminatorType = DiscriminatorType.STRING
)
public abstract class ProgresoMision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "donante_id", nullable = false)
    private Donante donante;

    @ManyToOne(optional = false)
    @JoinColumn(name = "mision_id", nullable = false)
    private Mision mision;

    @Column(name = "progreso_actual", nullable = false)
    private Integer progresoActual = 0;

    @Column(nullable = false)
    protected boolean completada = false;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDateTime fechaInicio;

    @Column(name = "fecha_completada")
    private LocalDateTime fechaCompletada;

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "insigna_id")
    private Insignia insignia;

    public abstract void procesarDonacion(RegistroDonacion registroDonacion, Donacion donacionEntregada);

    protected void actualizarProgreso(int nuevoProgreso) {
        this.progresoActual = nuevoProgreso;
        verificarCompletitud();
    }

    protected void verificarCompletitud() {
        if (completada || !misionCompletada()) {
            return;
        }

        completar();
    }

    public boolean misionCompletada() {
        return progresoActual >= getObjetivo();
    }

    public int getObjetivo() {
        return mision.getCantidadNecesaria();
    }

    public int getProgresoRestante() {
        return Math.max(0, getObjetivo() - progresoActual);
    }

    public void actualizarVigencia(java.time.LocalDate hoy) {
        // La mayoría de las misiones conserva su progreso indefinidamente.
    }

    public void completar() {
        if (completada) return;
        this.completada = true;
        this.fechaCompletada = LocalDateTime.now();
        this.insignia = mision.crearInsigna();
        donante.registrarMisionCompletada(this);
    }
}

