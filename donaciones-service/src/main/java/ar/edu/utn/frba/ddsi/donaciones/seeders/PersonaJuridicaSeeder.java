package ar.edu.utn.frba.ddsi.donaciones.seeders;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.*;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.observers.IObserver;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.*;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaJuridicaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class PersonaJuridicaSeeder {

  private final IPersonaJuridicaRepository repo;
  private final IObserver notificationObserver;

  public void seed() {

    if (!repo.findAll().isEmpty()) return;

    PersonaJuridica j1 = new PersonaJuridica();
    j1.setRazonSocial("Mercado Libre SRL");
    j1.setTipoOrganizacion(TipoOrganizacion.EMPRESA);
    j1.setRubro(Rubro.TECNOLOGIA);
    j1.setTipoDocumento(TipoDoc.CUIT);
    j1.setNroDocumento("30712345678");
    j1.agregarObserver(notificationObserver);

    List<Contacto> contactos1 = new ArrayList<>();
    contactos1.add(new Contacto("contacto@mercadolibre.com", TipoContacto.CORREO, true));
    j1.setContactos(contactos1);

    List<Representante> reps1 = new ArrayList<>();
    reps1.add(new Representante("Juan", "Perez", "Gerente", "1166667777"));
    reps1.add(new Representante("Maria", "Lopez", "Apoderada", "1155554444"));
    j1.setRepresentantes(reps1);

    PersonaJuridica j2 = new PersonaJuridica();
    j2.setRazonSocial("Fundacion Solidaria Argentina");
    j2.setTipoOrganizacion(TipoOrganizacion.ONG);
    j2.setRubro(Rubro.CONSTRUCCION);
    j2.setTipoDocumento(TipoDoc.CUIT);
    j2.setNroDocumento("30987654321");
    j2.agregarObserver(notificationObserver);

    List<Contacto> contactos2 = new ArrayList<>();
    contactos2.add(new Contacto("info@fundacionsolidaria.org", TipoContacto.CORREO, true));
    j2.setContactos(contactos2);

    List<Representante> reps2 = new ArrayList<>();
    reps2.add(new Representante("Laura", "Martinez", "Directora", "1177778888"));
    j2.setRepresentantes(reps2);

    repo.save(j1);
    repo.save(j2);
  }
}