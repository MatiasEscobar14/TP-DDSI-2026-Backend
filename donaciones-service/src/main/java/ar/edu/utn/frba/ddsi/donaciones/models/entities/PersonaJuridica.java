package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.Rubro;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoDoc;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoOrganizacion;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
public class PersonaJuridica {
    @Setter
    private String razonSocial;
    @Setter
    private TipoOrganizacion tipoOrganizacion;
    @Setter
    private Rubro rubro;
    @Setter
    private TipoDoc tipoDoc;
    @Setter
    private Integer nroDocumento;
    private List<Contacto> contactos;
    private List<PersonaHumana> representantes;

    public PersonaJuridica(String razonSocial,
                           TipoDoc tipoDoc,
                           String nroDocumento){
        this.razonSocial = razonSocial;
        this.tipoDoc = tipoDoc;
        this.nroDocumento = nroDocumento;
    }

    public void addContacts(Contacto ... contacts){
        this.contactos.addAll(List.of(contacts));
    }
}
