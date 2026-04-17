package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.Rubro;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoDoc;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoOrganizacion;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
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
    private TipoDoc tipoDocumento;
    @Setter
    private String nroDocumento;
    private List<Contacto> contactos;
    private List<PersonaHumana> representantes;

    public PersonaJuridica(String razonSocial,
                           TipoDoc tipoDocumento,
                           String nroDocumento) {
        this.razonSocial = razonSocial;
        this.tipoDocumento = tipoDocumento;
        this.nroDocumento = nroDocumento;
        this.contactos = new ArrayList<>();
    }

    public void addContact(Contacto contacto) {
        if (contacto != null) {
            this.contactos.add(contacto);
        }
    }

}
