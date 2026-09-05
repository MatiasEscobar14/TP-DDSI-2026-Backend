package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.Unidad;
import lombok.AllArgsConstructor;
import lombok.Data;

import lombok.NoArgsConstructor;


import java.time.LocalDate;
import jakarta.persistence.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "bien")
public class Bien {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "descripcion", nullable = false)
    private String descripcion;
    @Column(name = "foto_id", nullable = true)
    private Foto foto;
    @ManyToOne
    @JoinColumn(name = "subcategorias_id", referencedColumnName = "id")
    private SubCategoria subCategoria;
    @Column(name = "esta_usado", nullable = false)
    private Boolean estaUsado;
    @Column(name = "fecha_vencimiento", nullable = false)
    private LocalDate fechaVencimiento;
    @Enumerated(EnumType.STRING)
    private Unidad unidad;
    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;

    public Bien(String descripcion,
                Unidad unidad,
                Integer cantidad){
        this.descripcion = descripcion;
        this.unidad = unidad;
        this.cantidad = cantidad;
    }
}
