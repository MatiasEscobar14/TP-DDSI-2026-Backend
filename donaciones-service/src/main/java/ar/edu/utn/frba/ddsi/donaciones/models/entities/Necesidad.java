package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoNecesidad;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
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
    @Column(name = "completada", nullable = false)
    private Boolean completada = false;
    @Column(name = "cantidad_requerida", nullable = false)
    private Integer cantidadRequerida;
    @ManyToOne
    @JoinColumn(name = "entidad_beneficiaria_id", referencedColumnName = "id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private EntidadBeneficiaria entidadBeneficiaria;
}
