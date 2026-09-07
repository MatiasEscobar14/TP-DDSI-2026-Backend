package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@NoArgsConstructor
@Getter @Setter
@Entity
@Table(name = "registro_donacion")
public class RegistroDonacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "descripcion", nullable = false)
    private String descripcion;
    @OneToMany(fetch = FetchType.EAGER)
    @JoinColumn(name = "registro_donacion_id")
    private List<Donacion> donaciones = new ArrayList<>();
    @ManyToOne
    @JoinColumn(name = "donante_humano", referencedColumnName = "id")
    private PersonaHumana donanteHumano;
    @ManyToOne
    @JoinColumn(name = "donante_juridico", referencedColumnName = "id")
    private PersonaJuridica donanteJuridico;
    @Transient
    private List<Bien> bienes = new ArrayList<>();
    @ManyToOne
    @JoinColumn(name = "entidad_beneficiaria", referencedColumnName = "id")
    private EntidadBeneficiaria entidadBeneficiaria;
    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;
    @Column(name = "ultima_fecha_modificacion", nullable = false)
    private LocalDateTime fechaUltimaModificacion;

    public RegistroDonacion(String descripcion) {
        this.descripcion = descripcion;
    }
}
