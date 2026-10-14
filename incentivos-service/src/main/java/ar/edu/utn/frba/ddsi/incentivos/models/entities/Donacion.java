package ar.edu.utn.frba.ddsi.incentivos.models.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter @Setter
@NoArgsConstructor
@Entity
@Table(name = "donaciones")
public class Donacion {
    @Id
    private Long id;
    @ManyToOne
    @JoinColumn(name = "donante_id", referencedColumnName = "id", nullable = false)
    private Donante donante;
    @ManyToOne
    @JoinColumn(name = "subcategoria_id", referencedColumnName = "id", nullable = false)
    private Subcategoria subcategoria;
    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "donacion_id", nullable = false)
    private List<Bien> bienes = new ArrayList<>();
    @Column(name = "entregada_exitosamente", nullable = false)
    private Boolean entregadaExitosamente = false;

    public Donacion(Long id,
                    Donante donante,
                    LocalDateTime fechaCreacion) {
        this.id = id;
        this.donante = donante;
        this.fechaCreacion = fechaCreacion;
    }

    public void agregarBien(Bien bien) {
        this.bienes.add(bien);
    }
}
