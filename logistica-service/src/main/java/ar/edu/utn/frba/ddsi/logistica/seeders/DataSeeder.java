package ar.edu.utn.frba.ddsi.logistica.seeders;

import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Contacto;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donante;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Ubicacion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.logistica.models.enums.TipoContacto;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.ICamionRepository;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IEntregaRepository;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IRutaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.List;
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
  private final ICamionRepository camionRepository;
  private final IEntregaRepository entregaRepository;
  private final IRutaRepository rutaRepository;

  @Override
  public void run(String... args) {

    if (!camionRepository.findAll().isEmpty()) {
      return;
    }

    // CAMIÓN

    Camion camion = new Camion();

    camion.setPatente("AA123BB");
    camion.setCapacidadCarga(5000.0);
    camion.setCapacidadVolumen(25.0);
    camion.setAltura(3.0);
    camion.setEstaEnDeposito(true);

    camionRepository.save(camion);

    // DONANTE

    Contacto contactoDonante = new Contacto();
    contactoDonante.setTipoContacto(TipoContacto.CORREO);
    contactoDonante.setDetalle("donante@mail.com");
    contactoDonante.setPredeterminado(true);

    Donante donante = new Donante();
    donante.setIdDonante(1L);
    donante.setNombre("Juan Pérez");
    donante.setContactos(List.of(contactoDonante));

    // ENTIDAD BENEFICIARIA

    Contacto contactoEntidad = new Contacto();
    contactoEntidad.setTipoContacto(TipoContacto.CORREO);
    contactoEntidad.setDetalle("hogar@mail.com");
    contactoEntidad.setPredeterminado(true);

    Ubicacion ubicacion = new Ubicacion();
    ubicacion.setDireccion("Av. Siempre Viva 123");
    ubicacion.setLatitud("-34.6037");
    ubicacion.setLongitud("-58.3816");

    EntidadBeneficiaria entidad = new EntidadBeneficiaria();
    entidad.setRazonSocial("Hogar San José");
    entidad.setUbicacion(ubicacion);
    entidad.setContacto(List.of(contactoEntidad));

    // DONACIÓN

    Donacion donacion = new Donacion();
    donacion.setIdDonacion(1L);
    donacion.setEstado(EstadoDonacion.ASIGNACION_REALIZADA);
    donacion.setDonante(donante);
    donacion.setEntidadDestino(entidad);


    Entrega entrega = new Entrega();
    entrega.setDonacion(donacion);

    entregaRepository.save(entrega);


    Ruta ruta = new Ruta(camion);
    ruta.setCamionAsignado(camion);
    ruta.setEntregaIds(List.of(entrega.getId()));
    ruta.setFechaPlanificacion(LocalDateTime.now());
    ruta.setEnCurso(false);

    rutaRepository.save(ruta);
    camion.reservar("seed", java.time.LocalDate.now());
    camion.confirmarAsignacion("seed", ruta.getId());
    ruta.asignarEntregas(List.of(entrega), "Seeder");
    camionRepository.save(camion);
    entregaRepository.save(entrega);
    rutaRepository.save(ruta);
  }
}