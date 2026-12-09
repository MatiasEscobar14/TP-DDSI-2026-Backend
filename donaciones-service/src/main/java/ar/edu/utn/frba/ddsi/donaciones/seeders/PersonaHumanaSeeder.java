package ar.edu.utn.frba.ddsi.donaciones.seeders;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.Genero;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoDoc;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoContacto;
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

  public void seed() {
    boolean primeraCarga = repo.count() == 0;



    PersonaHumana p1 = new PersonaHumana();
    p1.setUsuarioId(UsuariosSeeder.JUAN_PEREZ);
    p1.setNombre("Juan");
    p1.setApellido("Perez");
    p1.setFechaDeNacimiento(LocalDate.of(1998, 4, 10));
    p1.setTipoDocumento(TipoDoc.DNI);
    p1.setNroDocumento("40111222");
    p1.setGenero(Genero.MASCULINO);

    List<Contacto> contactos1 = new ArrayList<>();
    contactos1.add(new Contacto("juan@gmail.com", TipoContacto.CORREO, true));
    contactos1.add(new Contacto("+5491122334455", TipoContacto.WHATSAPP, false));
    p1.setContactos(contactos1);

    PersonaHumana p2 = new PersonaHumana();
    p2.setUsuarioId(UsuariosSeeder.CARLOS_GOMEZ);
    p2.setNombre("Carlos");
    p2.setApellido("Gomez");
    p2.setFechaDeNacimiento(LocalDate.of(1995, 9, 21));
    p2.setTipoDocumento(TipoDoc.DNI);
    p2.setNroDocumento("38999888");
    p2.setGenero(Genero.MASCULINO);

    List<Contacto> contactos2 = new ArrayList<>();
    contactos2.add(new Contacto("carlos@gmail.com", TipoContacto.CORREO, true));
    contactos2.add(new Contacto("+5491177788899", TipoContacto.WHATSAPP, false));
    p2.setContactos(contactos2);

    p1.setFechaUltimaInteraccion(java.time.LocalDateTime.now());
    p2.setFechaUltimaInteraccion(java.time.LocalDateTime.now());
    guardar(p1, 1L, primeraCarga);
    guardar(p2, 2L, primeraCarga);
    demo(14L, 3L, "f1", primeraCarga);
    demo(15L, 4L, "f3", primeraCarga);
    demo(16L, 5L, "f4", primeraCarga);
    demo(17L, 6L, "f5", primeraCarga);
    demo(18L, 7L, "f5b", primeraCarga);
    demo(19L, 8L, "f6", primeraCarga);
    demo(20L, 9L, "f7", primeraCarga);
    demo(21L, 10L, "error1", primeraCarga);
    demo(22L, 11L, "error2", primeraCarga);
    demo(23L, 12L, "error3", primeraCarga);
    demo(24L, 13L, "resiliencia", primeraCarga);
  }

  private void demo(long usuarioId, long idEsperado, String escenario, boolean primeraCarga) {
    PersonaHumana p = new PersonaHumana();
    p.setUsuarioId(usuarioId);
    p.setNombre("Donante");
    p.setApellido(escenario.toUpperCase(java.util.Locale.ROOT));
    p.setFechaDeNacimiento(LocalDate.of(1990, 1, 1));
    p.setTipoDocumento(TipoDoc.DNI);
    p.setNroDocumento(Long.toString(88000000L + usuarioId));
    p.setGenero(Genero.X);
    p.setFechaUltimaInteraccion(java.time.LocalDateTime.now());
    p.setContactos(new ArrayList<>(List.of(
        new Contacto(escenario + "-donante@donatrack.test", TipoContacto.CORREO, true))));
    guardar(p, idEsperado, primeraCarga);
  }

  private void guardar(PersonaHumana p, long esperado, boolean primeraCarga) {
    if (repo.existsByUsuarioId(p.getUsuarioId())) return;
    p = repo.saveAndFlush(p);
    if (primeraCarga && !Long.valueOf(esperado).equals(p.getId()))
      throw new IllegalStateException("ID de donante inesperado: " + p.getUsuarioId());
  }
}
