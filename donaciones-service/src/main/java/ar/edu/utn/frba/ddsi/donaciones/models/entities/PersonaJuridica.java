package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.Rubro;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoDoc;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoOrganizacion;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "persona_juridica",
        indexes = @Index(name = "idx_persona_juridica_nro_documento", columnList = "nro_documento")
)
public class PersonaJuridica {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "usuario_id", nullable = false, unique = true)
    private Long usuarioId;
    @Column(name = "razon_social", nullable = false)
    private String razonSocial;
    @Enumerated(EnumType.STRING)
    private TipoOrganizacion tipoOrganizacion;
    @Enumerated(EnumType.STRING)
    private Rubro rubro;
    @Enumerated(EnumType.STRING)
    private TipoDoc tipoDocumento;
    @Column(name = "nro_documento", nullable = false)
    private String nroDocumento;
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "persona_juridica_contactos", joinColumns = @JoinColumn(name = "persona_juridica_id"))
    private List<Contacto> contactos = new ArrayList<>();
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "representantes", joinColumns = @JoinColumn(name = "persona_juridica_id"))
    private List<Representante> representantes = new ArrayList<>();
    @Column(name = "fecha_Ult_Interaccion")
    private LocalDateTime fechaUltimaInteraccion;

    public PersonaJuridica(String razonSocial,
                           TipoDoc tipoDocumento,
                           String nroDocumento) {
        this.razonSocial = razonSocial;
        this.tipoDocumento = tipoDocumento;
        this.nroDocumento = nroDocumento;
    }

    public void addContact(Contacto contacto) {
        if (contacto != null) {
            this.contactos.add(contacto);
        }
    }
}
