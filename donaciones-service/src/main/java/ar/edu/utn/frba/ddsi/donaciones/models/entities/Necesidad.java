package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoNecesidad;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import jakarta.persistence.*;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "necesidad")
public class Necesidad {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "subcategoria_id", referencedColumnName = "id")
    private SubCategoria subCategoria;
    @Column(name = "frecuencia_en_dias")
    private Integer frecuenciaEnDias;
    @Column(name = "descripcion", nullable = false)
    private String descripcion;
    @Enumerated(EnumType.STRING)
    private TipoNecesidad tipoNecesidad;
    @Column(name = "completada", nullable = false)
    private Boolean completada = false;
    @Column(name = "cantidad_requerida", nullable = false)
    private Integer cantidadRequerida;
    @Column(name = "cantidad_satisfecha", nullable = false)
    private Integer cantidadSatisfecha = 0;
    // Sólo se usa en necesidades recurrentes, para saber cuándo vence el período vigente
    @Column(name = "fecha_inicio_periodo")
    private LocalDate fechaInicioPeriodo;
    @ManyToOne
    @JoinColumn(name = "entidad_beneficiaria_id", referencedColumnName = "id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private EntidadBeneficiaria entidadBeneficiaria;

    public void registrarCantidadSatisfecha(int cantidad) {
        this.cantidadSatisfecha += cantidad;

        if (this.cantidadSatisfecha >= this.cantidadRequerida) {
            this.completada = true;
        }
    }

    public void reiniciarPeriodo() {
        this.cantidadSatisfecha = 0;
        this.completada = false;
        this.fechaInicioPeriodo = LocalDate.now();
    }

    public boolean periodoVencido() {
        return tipoNecesidad == TipoNecesidad.RECURRENTE
                && fechaInicioPeriodo != null
                && frecuenciaEnDias != null
                && !LocalDate.now().isBefore(fechaInicioPeriodo.plusDays(frecuenciaEnDias));
    }
}
