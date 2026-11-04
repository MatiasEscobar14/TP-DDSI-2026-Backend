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
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoEntrega;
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

    // 1. CAMIONES
    Camion camion = new Camion();
    camion.setPatente("AA123BB");
    camion.setCapacidadCarga(5000.0);
    camion.setCapacidadVolumen(25.0);
    camion.setAltura(3.0);
    camion.setEstaEnDeposito(true);
    camionRepository.save(camion);

    Camion camion2 = new Camion();
    camion2.setPatente("TRK-999");
    camion2.setCapacidadCarga(4000.0);
    camion2.setCapacidadVolumen(20.0);
    camion2.setAltura(4.0);
    camion2.setEstaEnDeposito(true);
    camionRepository.save(camion2);

    // 2. DONANTE
    Contacto contactoDonante = new Contacto();
    contactoDonante.setTipoContacto(TipoContacto.CORREO);
    contactoDonante.setDetalle("donante@mail.com");
    contactoDonante.setPredeterminado(true);

    Donante donante = new Donante();
    donante.setIdDonante(1L);
    donante.setNombre("Juan Pérez");
    donante.setContactos(List.of(contactoDonante));

    // 3. ENTIDAD BENEFICIARIA
    Ubicacion ubicacion = new Ubicacion();
    ubicacion.setDireccion("Av. Siempre Viva 123");
    ubicacion.setLatitud("-34.6037");
    ubicacion.setLongitud("-58.3816");

    EntidadBeneficiaria entidad = new EntidadBeneficiaria();
    entidad.setRazonSocial("Hogar San José");
    entidad.setUbicacion(ubicacion);

    // 4. DONACIONES Y ENTREGAS DE PRUEBA
    Donacion donacion1 = new Donacion();
    donacion1.setIdDonacion(1L);
    donacion1.setEstado(EstadoDonacion.LISTA_PARA_ENTREGAR);
    donacion1.setDonante(donante);
    donacion1.setEntidadDestino(entidad);

    Entrega entrega1 = new Entrega();
    entrega1.setDonacion(donacion1);
    entrega1.setEstado(EstadoEntrega.PENDIENTE);
    entregaRepository.save(entrega1);

    Donacion donacion2 = new Donacion();
    donacion2.setIdDonacion(2L);
    donacion2.setEstado(EstadoDonacion.LISTA_PARA_ENTREGAR);
    donacion2.setDonante(donante);
    donacion2.setEntidadDestino(entidad);

    Entrega entrega2 = new Entrega();
    entrega2.setDonacion(donacion2);
    entrega2.setEstado(EstadoEntrega.PENDIENTE);
    entregaRepository.save(entrega2);

    // 5. RUTA INICIAL (Usando entrega1.getId() que devuelve String)
    Ruta ruta = new Ruta(camion);
    ruta.setCamionAsignado(camion);
    // Si tu Ruta espera una lista de String para los IDs de entrega:
    ruta.setEntregaIds(List.of(entrega1.getId()));
    ruta.setFechaPlanificacion(LocalDateTime.now());
    ruta.setEnCurso(false);
    rutaRepository.save(ruta);
  }
}