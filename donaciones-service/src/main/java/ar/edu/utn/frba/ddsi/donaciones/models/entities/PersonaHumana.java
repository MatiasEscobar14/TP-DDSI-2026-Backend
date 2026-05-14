package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.Genero;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoDoc;
import ar.edu.utn.frba.ddsi.incentivos.models.enums.TipoPersona;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
public class PersonaHumana {
    @Setter
    private String nombre;
    @Setter
    private String apellido;
    @Setter
    private LocalDate fechaDeNacimiento;
    @Setter
    private TipoDoc tipoDocumento;
    @Setter
    private String nroDocumento;
    @Setter
    private Genero genero;
    @Setter
    private Ubicacion ubicacion;
    private List<Contacto> contactos;

    public PersonaHumana(String nombre,
                         TipoDoc tipoDocumento,
                         String nroDocumento){
        this.nombre = nombre;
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
