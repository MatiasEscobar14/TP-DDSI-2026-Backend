package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "donaciones")
public class Donacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToMany(mappedBy = "donacion", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Bien> bienes;
    @ManyToOne
    @JoinColumn(name = "subcategoria_id", referencedColumnName = "id", nullable = false)
    private SubCategoria subCategoria;
    @Column(name = "descripcion", nullable = false)
    private String descripcion;
    @ManyToOne
    private PersonaHumana donanteHumano;
    @ManyToOne
    private PersonaJuridica donanteJuridico;
    @ManyToOne
    @JoinColumn(name = "entidad_beneficiaria_id", referencedColumnName = "id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private EntidadBeneficiaria entidadAsignada;
    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;
    @Column(name = "ultima_fecha_modificacion", nullable = false)
    private LocalDateTime fechaUltimaModificacion;
    @Enumerated(EnumType.STRING)
    private EstadoDonacion estado;
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "historial_estados_donacion", joinColumns = @JoinColumn(name = "donacion_id"))
    @OrderColumn
    private List<HistorialEstadoDonacion> historialEstados = new ArrayList<>();

    private Long ultimaSecuenciaLogistica;

    public boolean esCambioLogisticoRepetido(Long secuencia) {
        return secuencia != null && secuencia <= (ultimaSecuenciaLogistica == null ? 0 : ultimaSecuenciaLogistica);
    }
    public void validarSecuenciaLogistica(Long secuencia) {
        if (secuencia != null && secuencia != (ultimaSecuenciaLogistica == null ? 1 : ultimaSecuenciaLogistica + 1))
            throw new IllegalStateException("Falta un cambio de estado logístico anterior");
    }
    public void confirmarSecuenciaLogistica(Long secuencia) {
        if (secuencia != null) ultimaSecuenciaLogistica = secuencia;
    }

    public void asignar(EntidadBeneficiaria entidadAsignada) {
        setEntidadAsignada(entidadAsignada);
    }
}
