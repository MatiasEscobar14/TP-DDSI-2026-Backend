package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.observers.IObserver;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.Rubro;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoDoc;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoOrganizacion;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PersonaJuridica {
    private Long id;
    private String razonSocial;
    private TipoOrganizacion tipoOrganizacion;
    private Rubro rubro;
    private TipoDoc tipoDocumento;
    private String nroDocumento;
    private List<Contacto> contactos = new ArrayList<>();
    private List<Representante> representantes = new ArrayList<>();
    private LocalDateTime fechaUltimaInteraccion = LocalDateTime.now();
    private List<IObserver> observers = new ArrayList<>();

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

    public void agregarObserver(IObserver observer) {
        this.observers.add(observer);
    }

    public void notificarInactividad() {
        this.observers.forEach(o -> o.serNotificadoPorInactividad(this));
    }
}
