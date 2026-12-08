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
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.data.mongodb.core.MongoTemplate;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Deposito;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.UbicacionCamion;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IDepositoRepository;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.List;
@Component
@RequiredArgsConstructor
public class DataSeeder implements SmartInitializingSingleton {
  private final ICamionRepository camionRepository;
  private final IEntregaRepository entregaRepository;
  private final IRutaRepository rutaRepository;
  private final IDepositoRepository depositoRepository;
  private final MongoTemplate mongoTemplate;

  private static final String DIRECCION_DEPOSITO = "Medrano 951";
  private static final String LATITUD_DEPOSITO = "-34.59860";
  private static final String LONGITUD_DEPOSITO = "-58.42020";

  @Override
  public void afterSingletonsInstantiated() {
    // Antes del arranque de los componentes Lifecycle y de ContextRefreshedEvent
    // (HTTP, listeners y tareas programadas). Cualquier fallo aborta el inicio.
    var base = mongoTemplate.getDb();
    if (!"logistica_db".equals(base.getName())) {
      throw new IllegalStateException("La reinicialización requiere la base logistica_db; no se eliminará otra base");
    }
    base.drop();

    Ubicacion ubicacionDeposito = new Ubicacion();
    ubicacionDeposito.setDireccion(DIRECCION_DEPOSITO);
    ubicacionDeposito.setLatitud(LATITUD_DEPOSITO);
    ubicacionDeposito.setLongitud(LONGITUD_DEPOSITO);
    Deposito deposito = new Deposito();
    deposito.setId("deposito-central");
    deposito.setNombre("Depósito central");
    deposito.setUbicacion(ubicacionDeposito);
    depositoRepository.save(deposito);

    // CAMIÓN

    Camion camion = new Camion();

    camion.setPatente("AA123BB");
    camion.setCodigo("CAM-01");
    camion.setCapacidadCarga(5000.0);
    camion.setCapacidadVolumen(25.0);
    camion.setAltura(3.0);
    camion.setEstaEnDeposito(true);
    camion.setUbicacionActual(new UbicacionCamion(DIRECCION_DEPOSITO,
        Double.valueOf(LATITUD_DEPOSITO), Double.valueOf(LONGITUD_DEPOSITO), LocalDateTime.now()));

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
    // La ruta ilustrativa preexistente no representa una operación real sobre Donaciones.
    // No reenviar su historial al arrancar ni alterar datos de otros flujos.
    entrega.setEstadosPublicados(entrega.getHistorialEstados().size());
    camionRepository.save(camion);
    entregaRepository.save(entrega);
    rutaRepository.save(ruta);

    // Flujo 5: libres, con conductor y sin rutas ni entregas precargadas.
    camionFlujo5("flujo5-camion-01", "F5-CAM-01", "AB501CD", "chofer@donatrack.test");
    camionFlujo5("flujo5-camion-02", "F5-CAM-02", "AB502CD", "chofer2@donatrack.test");
  }

  private void camionFlujo5(String id, String codigo, String patente, String conductor) {
    Camion camion = new Camion();
    camion.setId(id);
    camion.setCodigo(codigo);
    camion.setPatente(patente);
    camion.definirCapacidades(1000.0, 10.0, 3.0);
    camion.asignarConductor(conductor);
    camion.setEstaEnDeposito(true);
    camion.setUbicacionActual(new UbicacionCamion(DIRECCION_DEPOSITO,
        Double.valueOf(LATITUD_DEPOSITO), Double.valueOf(LONGITUD_DEPOSITO), LocalDateTime.now()));
    camionRepository.save(camion);
  }
}
