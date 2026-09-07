package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.Rubro;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoDoc;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoOrganizacion;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "persona_juridica")
public class PersonaJuridica extends Persona{

    @Column(name = "razon_social", nullable = false)
    private String razonSocial;
    @Enumerated(EnumType.STRING)
    private TipoOrganizacion tipoOrganizacion;
    @Enumerated(EnumType.STRING)
    private Rubro rubro;
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "representantes", joinColumns = @JoinColumn(name = "persona_juridica_id"))
    private List<Representante> representantes = new ArrayList<>();

    public PersonaJuridica(String razonSocial) {
        this.razonSocial = razonSocial;
    }

    public PersonaJuridica(String razonSocial, TipoDoc tipoDocumento, String nroDocumento) {
        super(tipoDocumento, nroDocumento);
        this.razonSocial = razonSocial;
    }

    @Override
    public String nombreCompleto() { return razonSocial; }

}
