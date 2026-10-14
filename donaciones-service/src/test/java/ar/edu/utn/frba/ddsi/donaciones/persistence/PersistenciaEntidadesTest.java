package ar.edu.utn.frba.ddsi.donaciones.persistence;

import static org.junit.jupiter.api.Assertions.*;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.*;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Matchmaking.ResultadoMatchmaking;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Tests de persistencia sobre los mapeos JPA. Corren contra H2 en memoria, así que
 * validan el modelo (relaciones, dueño de la FK, colecciones embebidas, cascadas)
 * pero no el DDL específico de MySQL.
 *
 * Cada test cubre una decisión de mapeo concreta que se tomó en el modelo.
 * @Transactional hace rollback al terminar cada test, así no se pisan entre sí.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PersistenciaEntidadesTest {

  @Autowired
  private EntityManager em;

  private long siguienteUsuarioId = 1;

  /** Fuerza el INSERT y limpia el contexto para que las lecturas vengan de la base. */
  private void sincronizarYLimpiar() {
    em.flush();
    em.clear();
  }

  // ---------------------------------------------------------------- Categoría

  @Test
  @DisplayName("SubCategoria persiste su Categoria como relación (no embebida)")
  void subCategoriaReferenciaSuCategoria() {

    Categoria categoria = new Categoria();
    categoria.setNombre("Alimentos");
    em.persist(categoria);

    SubCategoria subCategoria = new SubCategoria();
    subCategoria.setNombre("Arroz");
    subCategoria.setCategoria(categoria);
    em.persist(subCategoria);

    sincronizarYLimpiar();

    SubCategoria recuperada = em.find(SubCategoria.class, subCategoria.getId());

    assertNotNull(recuperada.getId(), "SubCategoria debe tener identidad propia");
    assertNotNull(recuperada.getCategoria());
    assertEquals("Alimentos", recuperada.getCategoria().getNombre());
  }

  // -------------------------------------------------------------------- Bien

  @Test
  @DisplayName("Foto se embebe en Bien sin pisar la descripción del bien")
  void fotoEmbebidaNoColisionaConLaDescripcionDelBien() {

    Bien bien = bienBasico(subCategoriaPersistida());

    Foto foto = new Foto();
    foto.setLink("http://fotos/arroz.jpg");
    foto.setDetalle("Foto del paquete");
    foto.setFechaDeCarga(LocalDateTime.now());
    bien.setFoto(foto);

    em.persist(bien);
    sincronizarYLimpiar();

    Bien recuperado = em.find(Bien.class, bien.getId());

    assertEquals("Arroz 1kg", recuperado.getDescripcion(), "descripción del bien");
    assertEquals("Foto del paquete", recuperado.getFoto().getDetalle(), "detalle de la foto");
    assertEquals("http://fotos/arroz.jpg", recuperado.getFoto().getLink());
  }

  @Test
  @DisplayName("Un Bien sin foto se persiste sin problemas")
  void bienSinFotoSePersiste() {

    Bien bien = bienBasico(subCategoriaPersistida());
    em.persist(bien);

    sincronizarYLimpiar();

    assertNotNull(em.find(Bien.class, bien.getId()));
  }

  // ---------------------------------------------------------------- Donación

  @Test
  @DisplayName("Los bienes de una donación se persisten con su FK y se recuperan")
  void donacionPersisteSusBienes() {

    SubCategoria subCategoria = subCategoriaPersistida();
    Donacion donacion = donacionBasica(subCategoria);

    Bien bien = bienBasico(subCategoria);
    bien.setDonacion(donacion);          // dueño de la FK
    donacion.setBienes(List.of(bien));

    em.persist(donacion);                // cascade = ALL arrastra el bien
    sincronizarYLimpiar();

    Donacion recuperada = em.find(Donacion.class, donacion.getId());

    assertEquals(1, recuperada.getBienes().size(),
        "Si la FK quedó en NULL, la colección vuelve vacía");
    assertEquals("Arroz 1kg", recuperada.getBienes().get(0).getDescripcion());
  }

  @Test
  @DisplayName("El historial de estados se guarda como colección embebida y conserva el orden")
  void historialDeEstadosSePersisteEnOrden() {

    Donacion donacion = donacionBasica(subCategoriaPersistida());

    donacion.getHistorialEstados().add(
        historial(null, EstadoDonacion.EN_DEPOSITO));
    donacion.getHistorialEstados().add(
        historial(EstadoDonacion.EN_DEPOSITO, EstadoDonacion.ENTREGADA));

    em.persist(donacion);
    sincronizarYLimpiar();

    Donacion recuperada = em.find(Donacion.class, donacion.getId());

    assertEquals(2, recuperada.getHistorialEstados().size());
    assertNull(recuperada.getHistorialEstados().get(0).getEstadoAnterior());
    assertEquals(EstadoDonacion.EN_DEPOSITO,
        recuperada.getHistorialEstados().get(0).getEstadoNuevo());
    assertEquals(EstadoDonacion.ENTREGADA,
        recuperada.getHistorialEstados().get(1).getEstadoNuevo(),
        "El @OrderColumn debe preservar el orden cronológico");
  }

  @Test
  @DisplayName("El estado se persiste como texto, no como ordinal")
  void estadoSeGuardaComoString() {

    Donacion donacion = donacionBasica(subCategoriaPersistida());
    donacion.setEstado(EstadoDonacion.ENTREGADA);
    em.persist(donacion);

    sincronizarYLimpiar();

    // Se lee la fila cruda en vez de una columna puntual: así el test no depende
    // de cómo cada motor normalice el nombre "estado_Donacion".
    Object[] fila = (Object[]) em.createNativeQuery(
            "SELECT * FROM donaciones WHERE id = " + donacion.getId())
        .getSingleResult();

    boolean guardadoComoTexto = Arrays.stream(fila)
        .anyMatch(valor -> "ENTREGADA".equals(String.valueOf(valor)));

    assertTrue(guardadoComoTexto,
        "El estado debe persistirse como texto: si se guarda el ordinal, "
            + "reordenar el enum corrompe los datos históricos");
  }

  // ------------------------------------------------------------- Donantes

  @Test
  @DisplayName("PersonaHumana guarda sus contactos como colección embebida")
  void personaHumanaPersisteContactos() {

    PersonaHumana persona = personaHumanaBasica();
    persona.getContactos().add(new Contacto("juan@mail.com", TipoContacto.CORREO, true));
    persona.getContactos().add(new Contacto("+5491122334455", TipoContacto.WHATSAPP, false));

    em.persist(persona);
    sincronizarYLimpiar();

    PersonaHumana recuperada = em.find(PersonaHumana.class, persona.getId());

    assertEquals(2, recuperada.getContactos().size());
    assertEquals(TipoContacto.CORREO, recuperada.getContactos().get(0).getTipoContacto());
  }

  @Test
  @DisplayName("PersonaJuridica guarda contactos y representantes en tablas separadas")
  void personaJuridicaPersisteContactosYRepresentantes() {

    PersonaJuridica juridica = new PersonaJuridica();
    juridica.setUsuarioId(siguienteUsuarioId++);
    juridica.setRazonSocial("Fundación Solidaria");
    juridica.setTipoDocumento(TipoDoc.CUIT);
    juridica.setNroDocumento("30987654321");
    juridica.getContactos().add(new Contacto("info@fundacion.org", TipoContacto.CORREO, true));
    juridica.getRepresentantes().add(new Representante("Laura", "Martinez", "Directora", "1177778888"));

    em.persist(juridica);
    sincronizarYLimpiar();

    PersonaJuridica recuperada = em.find(PersonaJuridica.class, juridica.getId());

    assertEquals(1, recuperada.getContactos().size());
    assertEquals(1, recuperada.getRepresentantes().size());
    assertEquals("Directora", recuperada.getRepresentantes().get(0).getCargo());
  }

  // -------------------------------------------------- Entidad beneficiaria

  @Test
  @DisplayName("EntidadBeneficiaria persiste su ubicación en cascada y sus contactos")
  void entidadPersisteUbicacionYContactos() {

    EntidadBeneficiaria entidad = entidadBasica();
    entidad.getContactosRepresentantes()
        .add(new Contacto("contacto@entidad.org", TipoContacto.CORREO, true));

    em.persist(entidad);
    sincronizarYLimpiar();

    EntidadBeneficiaria recuperada = em.find(EntidadBeneficiaria.class, entidad.getId());

    assertNotNull(recuperada.getUbicacion(), "cascade = ALL debe persistir la ubicación");
    assertEquals("Buenos Aires", recuperada.getUbicacion().getProvincia());
    assertEquals("Av. Siempre Viva 742", recuperada.getUbicacion().getDireccion());
    assertEquals(1, recuperada.getContactosRepresentantes().size());
  }

  @Test
  @DisplayName("Las donaciones asignadas se ven desde la entidad beneficiaria")
  void relacionBidireccionalEntidadDonacion() {

    EntidadBeneficiaria entidad = entidadBasica();
    em.persist(entidad);

    Donacion donacion = donacionBasica(subCategoriaPersistida());
    donacion.setEntidadAsignada(entidad);       // dueño de la FK
    em.persist(donacion);

    sincronizarYLimpiar();

    EntidadBeneficiaria recuperada = em.find(EntidadBeneficiaria.class, entidad.getId());

    assertEquals(1, recuperada.getDonacionesRecibidas().size());
    assertEquals(entidad.getId(),
        recuperada.getDonacionesRecibidas().get(0).getEntidadAsignada().getId());
  }

  // ------------------------------------------------------------ Matchmaking

  @Test
  @DisplayName("Una misma necesidad puede estar en varios resultados de matchmaking")
  void necesidadCompartidaEntreResultados() {

    EntidadBeneficiaria entidad = entidadBasica();
    em.persist(entidad);

    Necesidad necesidad = necesidadBasica(entidad, subCategoriaPersistida());
    em.persist(necesidad);

    ResultadoMatchmaking primero = new ResultadoMatchmaking(1L, List.of(necesidad));
    ResultadoMatchmaking segundo = new ResultadoMatchmaking(2L, List.of(necesidad));
    em.persist(primero);
    em.persist(segundo);

    sincronizarYLimpiar();

    ResultadoMatchmaking r1 = em.find(ResultadoMatchmaking.class, primero.getId());
    ResultadoMatchmaking r2 = em.find(ResultadoMatchmaking.class, segundo.getId());

    // Con @OneToMany el segundo resultado le "robaba" la necesidad al primero.
    assertEquals(1, r1.getNecesidadesResultado().size(),
        "El primer resultado no debe perder su necesidad al crearse el segundo");
    assertEquals(1, r2.getNecesidadesResultado().size());
    assertEquals(necesidad.getId(), r1.getNecesidadesResultado().get(0).getId());
    assertEquals(necesidad.getId(), r2.getNecesidadesResultado().get(0).getId());
  }

  // ------------------------------------------------------------- Necesidad

  @Test
  @DisplayName("Necesidad arranca sin completar y queda ligada a su entidad")
  void necesidadSePersisteConSuEntidad() {

    EntidadBeneficiaria entidad = entidadBasica();
    em.persist(entidad);

    Necesidad necesidad = necesidadBasica(entidad, subCategoriaPersistida());
    em.persist(necesidad);

    sincronizarYLimpiar();

    Necesidad recuperada = em.find(Necesidad.class, necesidad.getId());

    assertFalse(recuperada.getCompletada(), "completada debe tener default false, no NULL");
    assertEquals(entidad.getId(), recuperada.getEntidadBeneficiaria().getId());
    assertEquals(TipoNecesidad.EXTRAORDINARIA, recuperada.getTipoNecesidad());
  }

  // =========================================================== helpers

  private SubCategoria subCategoriaPersistida() {
    Categoria categoria = new Categoria();
    categoria.setNombre("Alimentos");
    em.persist(categoria);

    SubCategoria subCategoria = new SubCategoria();
    subCategoria.setNombre("Secos");
    subCategoria.setCategoria(categoria);
    em.persist(subCategoria);

    return subCategoria;
  }

  private Bien bienBasico(SubCategoria subCategoria) {
    Bien bien = new Bien();
    bien.setDescripcion("Arroz 1kg");
    bien.setSubCategoria(subCategoria);
    bien.setEstaUsado(false);
    bien.setUnidad(Unidad.UNIDAD);
    bien.setCantidad(10);
    return bien;
  }

  private Donacion donacionBasica(SubCategoria subCategoria) {
    Donacion donacion = new Donacion();
    donacion.setDescripcion("Donación de prueba");
    donacion.setSubCategoria(subCategoria);
    donacion.setEstado(EstadoDonacion.EN_DEPOSITO);
    donacion.setFechaCreacion(LocalDateTime.now());
    donacion.setFechaUltimaModificacion(LocalDateTime.now());
    return donacion;
  }

  private HistorialEstadoDonacion historial(EstadoDonacion anterior, EstadoDonacion nuevo) {
    HistorialEstadoDonacion historial = new HistorialEstadoDonacion();
    historial.setEstadoAnterior(anterior);
    historial.setEstadoNuevo(nuevo);
    historial.setFechaCambio(LocalDateTime.now());
    return historial;
  }

  private PersonaHumana personaHumanaBasica() {
    PersonaHumana persona = new PersonaHumana();
    persona.setUsuarioId(siguienteUsuarioId++);
    persona.setNombre("Juan");
    persona.setApellido("Perez");
    persona.setFechaDeNacimiento(LocalDate.of(1998, 4, 10));
    persona.setTipoDocumento(TipoDoc.DNI);
    persona.setNroDocumento("40111222");
    persona.setGenero(Genero.MASCULINO);
    return persona;
  }

  private EntidadBeneficiaria entidadBasica() {
    Ubicacion ubicacion = new Ubicacion();
    ubicacion.setPais("Argentina");
    ubicacion.setProvincia("Buenos Aires");
    ubicacion.setCiudad("CABA");
    ubicacion.setCodigoPostal("1425");
    ubicacion.setDireccion("Av. Siempre Viva 742");

    EntidadBeneficiaria entidad = new EntidadBeneficiaria();
    entidad.setUsuarioId(siguienteUsuarioId++);
    entidad.setRazonSocial("Comedor Los Pinos");
    entidad.setUbicacion(ubicacion);
    entidad.setFechaCreacion(LocalDateTime.now());
    entidad.setFechaUltimaModificacion(LocalDateTime.now());
    return entidad;
  }

  private Necesidad necesidadBasica(EntidadBeneficiaria entidad, SubCategoria subCategoria) {
    Necesidad necesidad = new Necesidad();
    necesidad.setDescripcion("Arroz para el comedor");
    necesidad.setSubCategoria(subCategoria);
    necesidad.setEntidadBeneficiaria(entidad);
    necesidad.setTipoNecesidad(TipoNecesidad.EXTRAORDINARIA);
    necesidad.setFrecuenciaEnDias(30);
    necesidad.setCantidadRequerida(50);
    return necesidad;
  }
}
