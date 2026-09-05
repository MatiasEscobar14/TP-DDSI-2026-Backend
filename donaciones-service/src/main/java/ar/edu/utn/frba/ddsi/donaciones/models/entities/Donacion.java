package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "donaciones")
public class Donacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Transient
    private List<Bien> bienes;
    @ManyToOne
    @JoinColumn(name = "subcategoria_id", referencedColumnName = "id", nullable = false)
    private SubCategoria subCategoria;
    @Column(name = "descripcion", nullable = false)
    private String descripcion;
    @ManyToMany
    private PersonaHumana donanteHumano;
    @ManyToMany
    private PersonaJuridica donanteJuridico;
    @ManyToOne
    @JoinColumn(name = "entidad_beneficiaria_id", referencedColumnName = "id", nullable = false)
    private EntidadBeneficiaria entidadAsignada;
    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;
    @Column(name = "ultima_fecha_modificacion", nullable = false)
    private LocalDateTime fechaUltimaModificacion;
    @Transient
    private EstadoDonacion estado;
    @Transient
    private List<HistorialEstadoDonacion> historialEstados = new ArrayList<>();

    public void asignar(EntidadBeneficiaria entidadAsignada) {
        setEntidadAsignada(entidadAsignada);
    }
}
