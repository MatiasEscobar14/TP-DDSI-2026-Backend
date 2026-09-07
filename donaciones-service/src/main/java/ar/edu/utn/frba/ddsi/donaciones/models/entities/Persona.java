package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoDoc;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;



@Inheritance(strategy = InheritanceType.JOINED)
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "persona")
public abstract class Persona {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    private TipoDoc tipoDocumento;
    @Column(name = "nro_documento", nullable = false)
    private String nroDocumento;
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "persona_contactos",
            joinColumns = @JoinColumn(name = "persona_id"))
    private List<Contacto> contactos = new ArrayList<>();
    @Column(name = "fecha_Ult_Interaccion")
    private LocalDateTime fechaUltimaInteraccion;



    public Persona(TipoDoc tipoDocumento, String nroDocumento) {
        this.tipoDocumento = tipoDocumento;
        this.nroDocumento = nroDocumento;
    }

    public void addContact(Contacto contacto) {
        if (contacto != null) {
            this.contactos.add(contacto);
        }
    }

    public abstract String nombreCompleto();
}


