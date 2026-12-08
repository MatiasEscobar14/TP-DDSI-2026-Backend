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

    private String estado;
    private Long versionEstado;
    private Long entidadBeneficiariaId;
    private LocalDateTime fechaEntrega;

    /** Una confirmación de entrega solo puede impactar las misiones una vez por donación. */
    public boolean aplicarEstadoConfirmado(String nuevo, Long version, Long entidad, LocalDateTime entrega) {
        if (!java.util.Set.of("EN_DEPOSITO", "ASIGNACION_REALIZADA", "LISTA_PARA_ENTREGAR", "EN_TRASLADO", "ENTREGADA", "ENTREGA_FALLIDA", "VENCIDA").contains(nuevo))
            throw new IllegalArgumentException("Estado desconocido");
        if (version == null || version < 1) throw new IllegalArgumentException("Falta versión confirmada por Donaciones");
        if (versionEstado != null && version <= versionEstado) return false;
        if ("ENTREGADA".equals(nuevo) && (entidad == null || entrega == null))
            throw new IllegalArgumentException("La entrega confirmada requiere entidad y fecha efectiva");
        estado = nuevo; versionEstado = version; entidadBeneficiariaId = entidad;
        if (!"ENTREGADA".equals(nuevo)) return false;
        fechaEntrega = entrega;
        boolean primeraEntrega = !Boolean.TRUE.equals(entregadaExitosamente);
        entregadaExitosamente = true;
        return primeraEntrega;
    }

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
