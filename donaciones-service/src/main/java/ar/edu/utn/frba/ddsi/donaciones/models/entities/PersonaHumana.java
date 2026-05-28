package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.observers.IObserver;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.Genero;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoDoc;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PersonaHumana {
    private Long id;
    private String nombre;
    private String apellido;
    private LocalDate fechaDeNacimiento;
    private TipoDoc tipoDocumento;
    private String nroDocumento;
    private Genero genero;
    private Ubicacion ubicacion;
    private List<Contacto> contactos = new ArrayList<>();
    private LocalDateTime fechaUltimaInteraccion = LocalDateTime.now();
    private List<IObserver> observers = new ArrayList<>();

    public PersonaHumana(String nombre,
                         TipoDoc tipoDocumento,
                         String nroDocumento){
        this.nombre = nombre;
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
