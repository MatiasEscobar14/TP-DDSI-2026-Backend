package ar.edu.utn.frba.ddsi.donaciones.seeders;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.Genero;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoDoc;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.observers.IObserver;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaHumanaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class PersonaHumanaSeeder {

  private final IPersonaHumanaRepository repo;
  private final IObserver notificationObserver;

  public void seed() {

    if (!repo.findAll().isEmpty()) return;

    PersonaHumana p1 = new PersonaHumana();
    p1.setNombre("Juan");
    p1.setApellido("Perez");
    p1.setFechaDeNacimiento(LocalDate.of(1998, 4, 10));
    p1.setTipoDocumento(TipoDoc.DNI);
    p1.setNroDocumento("40111222");
    p1.setGenero(Genero.MASCULINO);
    p1.agregarObserver(notificationObserver);

    List<Contacto> contactos1 = new ArrayList<>();
    contactos1.add(new Contacto("juan@gmail.com", TipoContacto.CORREO, true));
    contactos1.add(new Contacto("+5491122334455", TipoContacto.WHATSAPP, false));
    p1.setContactos(contactos1);

    PersonaHumana p2 = new PersonaHumana();
    p2.setNombre("Carlos");
    p2.setApellido("Gomez");
    p2.setFechaDeNacimiento(LocalDate.of(1995, 9, 21));
    p2.setTipoDocumento(TipoDoc.DNI);
    p2.setNroDocumento("38999888");
    p2.setGenero(Genero.MASCULINO);
    p2.agregarObserver(notificationObserver);

    List<Contacto> contactos2 = new ArrayList<>();
    contactos2.add(new Contacto("carlos@gmail.com", TipoContacto.CORREO, true));
    contactos2.add(new Contacto("+5491177788899", TipoContacto.WHATSAPP, false));
    p2.setContactos(contactos2);

    repo.save(p1);
    repo.save(p2);
  }
}