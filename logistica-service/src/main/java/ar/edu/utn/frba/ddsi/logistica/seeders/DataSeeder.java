package ar.edu.utn.frba.ddsi.logistica.seeders;

import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Ubicacion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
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
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donante;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Contacto;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Bien;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Foto;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.logistica.models.enums.TipoContacto;
import ar.edu.utn.frba.ddsi.logistica.models.enums.Unidad;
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
    // Sólo se carga la demo sobre Mongo vacío. No borrar datos al reiniciar un servicio.
    if (depositoRepository.existsById("deposito-central")) return;
    if (camionRepository.count() > 0 || entregaRepository.count() > 0 || rutaRepository.count() > 0)
      throw new IllegalStateException("Mongo de demostración contiene una carga parcial. Reinicializar el entorno completo.");

    var hoy = LocalDate.now(ZoneId.of("America/Argentina/Buenos_Aires")).atStartOfDay();
    var mes = hoy.withDayOfMonth(1);
    Ubicacion ubicacionDeposito = new Ubicacion();
    ubicacionDeposito.setDireccion(DIRECCION_DEPOSITO);
    ubicacionDeposito.setLatitud(LATITUD_DEPOSITO);
    ubicacionDeposito.setLongitud(LONGITUD_DEPOSITO);
    Deposito deposito = new Deposito();
    deposito.setId("deposito-central");
    deposito.setNombre("Depósito central");
    deposito.setUbicacion(ubicacionDeposito);
    // Guardar depósito al final para no marcar una carga incompleta como terminada.

    camion("flujo5-camion-01", "F5-CAM-01", "AB501CD", "chofer@donatrack.test", hoy);
    camion("flujo5-camion-02", "F5-CAM-02", "AB502CD", "chofer2@donatrack.test", hoy);
    Camion historico = camion("demo-historico", "HISTORICO", "AB700CD", "historico-chofer@donatrack.test", hoy);

    // Donaciones reales creadas y verificadas por Donaciones. Cada ruta activa tiene su propio camión.
    var aportes = List.of(
        new Aporte(2L, "F6-01", 8L, 19L, "Donante F6", "f6-donante@donatrack.test", 12L, 30L, "f6", "Arroz", 10, "EN_TRASLADO", hoy.minusDays(1), "f6"),
        new Aporte(3L, "ERROR3-01", 12L, 23L, "Donante ERROR3", "error3-donante@donatrack.test", 17L, 35L, "error3", "Arroz", 10, "EN_TRASLADO", hoy.minusDays(1), "error3"),
        new Aporte(4L, "RESILIENCIA-01", 13L, 24L, "Donante RESILIENCIA", "resiliencia-donante@donatrack.test", 18L, 36L, "resiliencia", "Arroz", 10, "EN_TRASLADO", hoy.minusDays(1), "resiliencia"),
        new Aporte(5L, "F7-PARCIAL", 9L, 20L, "Donante F7", "f7-donante@donatrack.test", 13L, 31L, "f7", "Sillas", 6, "ENTREGADA", hoy.minusDays(2), "historico"),
        new Aporte(6L, "F7-COMPLETA", 9L, 20L, "Donante F7", "f7-donante@donatrack.test", 13L, 31L, "f7", "Mesas", 1, "ENTREGADA", hoy.minusDays(3), "historico"),
        new Aporte(7L, "F7-RECURRENTE", 9L, 20L, "Donante F7", "f7-donante@donatrack.test", 13L, 31L, "f7", "Fideos", 100, "ENTREGADA", hoy.minusDays(8), "historico"),
        new Aporte(8L, "F8-JUAN-HABIL", 1L, 2L, "Juan Perez", "juan@gmail.com", 14L, 32L, "f8", "Arroz", 11, "ENTREGADA", mes.minusMonths(2).plusDays(1), "historico"),
        new Aporte(9L, "F8-JUAN-ALIMENTOS", 1L, 2L, "Juan Perez", "juan@gmail.com", 14L, 32L, "f8", "Arroz", 1, "ENTREGADA", mes.minusMonths(1).plusDays(1), "historico"),
        new Aporte(10L, "F8-JUAN-ROPA", 1L, 2L, "Juan Perez", "juan@gmail.com", 15L, 33L, "f8b", "Camisa", 1, "ENTREGADA", mes.minusMonths(1).plusDays(2), "historico"),
        new Aporte(11L, "F8-JUAN-RACHA", 1L, 2L, "Juan Perez", "juan@gmail.com", 14L, 32L, "f8", "Arroz", 1, "ENTREGADA", mes.minusMonths(1).plusDays(4), "historico"),
        new Aporte(12L, "F8-CARLOS-HABIL", 2L, 3L, "Carlos Gomez", "carlos@gmail.com", 14L, 32L, "f8", "Arroz", 11, "ENTREGADA", mes.minusMonths(4).plusDays(1), "historico"),
        new Aporte(13L, "F8-CARLOS-ALIMENTOS", 2L, 3L, "Carlos Gomez", "carlos@gmail.com", 14L, 32L, "f8", "Arroz", 1, "ENTREGADA", mes.minusMonths(4).plusDays(2), "historico"),
        new Aporte(14L, "F8-CARLOS-ROPA", 2L, 3L, "Carlos Gomez", "carlos@gmail.com", 15L, 33L, "f8b", "Camisa", 1, "ENTREGADA", mes.minusMonths(4).plusDays(3), "historico"),
        new Aporte(15L, "F8-CARLOS-RACHA-1", 2L, 3L, "Carlos Gomez", "carlos@gmail.com", 14L, 32L, "f8", "Arroz", 1, "ENTREGADA", mes.minusMonths(4).plusDays(5), "historico"),
        new Aporte(16L, "F8-CARLOS-RACHA-2", 2L, 3L, "Carlos Gomez", "carlos@gmail.com", 15L, 33L, "f8b", "Arroz", 1, "ENTREGADA", mes.minusMonths(3).plusDays(5), "historico"),
        new Aporte(17L, "F8-CARLOS-PARCIAL", 2L, 3L, "Carlos Gomez", "carlos@gmail.com", 14L, 32L, "f8", "Arroz", 5, "ENTREGADA", hoy, "historico")
    );
    for (Aporte a : aportes.stream().sorted(java.util.Comparator.comparing(Aporte::fecha)
        .thenComparing(Aporte::id)).toList()) {
      Camion camion = "ENTREGADA".equals(a.estado()) ? historico :
          camion("demo-" + a.chofer(), a.chofer().toUpperCase(java.util.Locale.ROOT) + "-CAM",
              "AB" + (600 + a.id()) + "CD", a.chofer() + "-chofer@donatrack.test", hoy);
      precargarRuta(a, camion);
    }
    historico.ponerFueraDeServicio();
    camionRepository.save(historico);
    depositoRepository.save(deposito);
  }

  private record Aporte(Long id, String descripcion, Long donanteId, Long usuarioDonante,
      String nombreDonante, String correoDonante, Long entidadId, Long usuarioEntidad,
      String entidadClave, String subcategoria, int cantidad, String estado,
      LocalDateTime fecha, String chofer) {}

  private void precargarRuta(Aporte a, Camion camion) {
    var donante = new Donante();
    donante.setIdDonante(a.donanteId());
    donante.setUsuarioId(a.usuarioDonante());
    donante.setNombre(a.nombreDonante());
    donante.setContactos(List.of(contacto(a.correoDonante())));

    var correoEntidad = a.entidadClave() + "-entidad@donatrack.test";
    var entidad = new EntidadBeneficiaria();
    entidad.setIdEntidad(a.entidadId());
    entidad.setUsuarioId(a.usuarioEntidad());
    entidad.setRazonSocial("Entidad " + a.entidadClave().toUpperCase(java.util.Locale.ROOT));
    entidad.setContacto(List.of(contacto(correoEntidad)));
    boolean alternativa = List.of("f5b", "f8b").contains(a.entidadClave());
    var destino = new Ubicacion();
    destino.setDireccion(alternativa ? "Av. Corrientes 5200" : "Av. Rivadavia 4500");
    destino.setLatitud(alternativa ? "-34.5986" : "-34.6195");
    destino.setLongitud(alternativa ? "-58.4386" : "-58.4313");
    entidad.setUbicacion(destino);

    var donacion = new Donacion();
    donacion.setIdDonacion(a.id());
    donacion.setRegistroDonacionId(a.id());
    donacion.setDonante(donante);
    donacion.setEntidadDestino(entidad);
    donacion.setEstado(EstadoDonacion.ASIGNACION_REALIZADA);
    var bien = new Bien();
    bien.setDescripcion(a.subcategoria() + " - " + a.descripcion());
    bien.setCantidad(a.cantidad());
    bien.setUnidad(Unidad.UNIDAD);
    donacion.setBienes(List.of(bien));

    var entrega = new Entrega();
    entrega.setId("demo-entrega-" + a.id());
    entrega.setIdDonacion(a.id());
    entrega.setDonacion(donacion);
    var ruta = new Ruta(camion);
    ruta.setId("demo-ruta-" + a.id());
    // Se utiliza el dominio existente; no se inventan solicitudes al proveedor de rutas.
    camion.reservar("precarga-" + a.id(), a.fecha().toLocalDate());
    camion.confirmarAsignacion("precarga-" + a.id(), ruta.getId());
    camion.setPlanificacionId(null);
    ruta.asignarEntregas(List.of(entrega), "Seeder");
    ruta.iniciarRuta(camion.getConductor());
    ruta.setFechaPlanificacion(a.fecha().plusSeconds(30));
    ruta.setFechaInicio(a.fecha().plusSeconds(90));
    entrega.setFechaInicioTraslado(ruta.getFechaInicio());

    if ("ENTREGADA".equals(a.estado())) {
      Foto foto = new Foto();
      foto.setPath("/demo/recepcion.svg");
      foto.setDescripcion("Imagen de prueba - recepción histórica de demostración");
      foto.setExtension("svg");
      foto.setFechaDeCarga(a.fecha().plusMinutes(2));
      entrega.confirmarRecepcion(List.of(foto), correoEntidad);
      entrega.setFechaEntrega(a.fecha().plusMinutes(2));
    }
    for (int i = 0; i < entrega.getHistorialEstados().size(); i++)
      entrega.getHistorialEstados().get(i).setFechaCambio(a.fecha().plusSeconds((i+2)*30L));

    // Esos estados ya existen en Donaciones; no reenviar eventos históricos al arrancar.
    entrega.setEstadosPublicados(entrega.getHistorialEstados().size());
    entregaRepository.save(entrega);
    rutaRepository.save(ruta);
    if ("ENTREGADA".equals(a.estado())) camion.registrarRegresoAlDeposito();
    camionRepository.save(camion);
  }

  private Camion camion(String id, String codigo, String patente, String conductor, LocalDateTime fecha) {
    Camion camion = new Camion();
    camion.setId(id);
    camion.setCodigo(codigo);
    camion.setPatente(patente);
    camion.definirCapacidades(1000.0, 10.0, 3.0);
    camion.asignarConductor(conductor);
    camion.setEstaEnDeposito(true);
    camion.setUbicacionActual(new UbicacionCamion(DIRECCION_DEPOSITO,
        Double.valueOf(LATITUD_DEPOSITO), Double.valueOf(LONGITUD_DEPOSITO), fecha));
    return camionRepository.save(camion);
  }

  private Contacto contacto(String correo) {
    Contacto c = new Contacto();
    c.setDetalle(correo);
    c.setTipoContacto(TipoContacto.CORREO);
    c.setPredeterminado(true);
    return c;
  }
}
