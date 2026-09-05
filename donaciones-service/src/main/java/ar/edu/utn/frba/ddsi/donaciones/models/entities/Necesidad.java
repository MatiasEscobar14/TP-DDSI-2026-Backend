package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoNecesidad;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;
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
    @Column(name = "frecuencia_en_dias", nullable = false)
    private Integer frecuenciaEnDias;
    @Column(name = "descripcion", nullable = false)
    private String descripcion;
    @Enumerated(EnumType.STRING)
    private TipoNecesidad tipoNecesidad;
    @Transient
    private Boolean completada;
    @Column(name = "cantidad_requerida", nullable = false)
    private Integer cantidadRequerida;
    @ManyToOne
    @JoinColumn(name = "entidad_beneficiaria_id", referencedColumnName = "id")
    private EntidadBeneficiaria entidadBeneficiaria;
}
