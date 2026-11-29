package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.Genero;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoDoc;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(
        name = "persona_humana",
        indexes = @Index(name = "idx_persona_humana_nro_documento", columnList = "nro_documento")
)
public class PersonaHumana {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "usuario_id", nullable = false, unique = true)
    private Long usuarioId;
    @Column(name = "nombre", nullable = false)
    private String nombre;
    @Column(name = "apellido")
    private String apellido;
    @Column(name = "fecha_de_nacimiento")//hay que rehacer las tablas
    private LocalDate fechaDeNacimiento;
    @Enumerated(EnumType.STRING)
    private TipoDoc tipoDocumento;
    @Column(name = "nro_documento", nullable = false)
    private String nroDocumento;
    @Enumerated(EnumType.STRING)
    private Genero genero;
    @Embedded
    private Ubicacion ubicacion;
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "persona_humana_contactos", joinColumns = @JoinColumn(name = "persona_humana_id"))
    private List<Contacto> contactos = new ArrayList<>();
    @Column(name = "fecha_Ult_Interaccion")
    private LocalDateTime fechaUltimaInteraccion;

    public PersonaHumana(String nombre,
                         TipoDoc tipoDocumento,
                         String nroDocumento){
        this.nombre = nombre;
        this.tipoDocumento = tipoDocumento;
        this.nroDocumento = nroDocumento;
    }

    public String getNombreCompleto() {
        if (apellido == null || apellido.isBlank()) {
            return nombre;
        }
        return nombre + " " + apellido;
    }

    public void addContact(Contacto contacto) {
        if (contacto != null) {
            this.contactos.add(contacto);
        }
    }
}
