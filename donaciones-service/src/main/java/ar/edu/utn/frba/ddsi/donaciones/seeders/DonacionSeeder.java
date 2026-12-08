package ar.edu.utn.frba.ddsi.donaciones.seeders;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Foto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.HistorialEstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.SubCategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IEntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaJuridicaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.ISubCategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion.*;

@Component
@RequiredArgsConstructor
public class DonacionSeeder {

  private static final String FOTO_FIDEOS = "/img/ejemplos/bien-fideos.svg";
  private static final String FOTO_TOMATE = "/img/ejemplos/bien-tomate.svg";

  private final IDonacionRepository repository;
  private final ISubCategoriaRepository subCategoriaRepository;
  private final IPersonaHumanaRepository personaHumanaRepository;
  private final IPersonaJuridicaRepository personaJuridicaRepository;
  private final IEntidadBeneficiariaRepository entidadRepository;

  public void seed() {

    if (repository.count() > 0) return;

    SubCategoria camisa = subCategoria("Camisa");
    SubCategoria pantalones = subCategoria("Pantalones");
    SubCategoria arroz = subCategoria("Arroz");
    SubCategoria fideos = subCategoria("Fideos");

    List<PersonaHumana> donantes = personaHumanaRepository.findAll();
    PersonaHumana juan = donantes.get(0);
    PersonaHumana carlos = donantes.get(1);

    EntidadBeneficiaria comedor = entidad("Comedor Los Pibes");
    EntidadBeneficiaria escuela = entidad("Escuela Rural N° 12");
    EntidadBeneficiaria centroCordoba = entidad("Centro Comunitario Barrio Güemes");
    EntidadBeneficiaria merendero = entidad("Merendero Manos Unidas");
    EntidadBeneficiaria hogar = entidad("Hogar Nuestra Señora del Valle");
    EntidadBeneficiaria redNorte = entidad("Red Solidaria del Norte");

    // ALIMENTOS
    repository.save(donacion("Arroz largo fino para comedor comunitario", arroz, juan, null, 2, EN_DEPOSITO, null,
        bien("Paquetes de arroz largo fino 1 kg", Unidad.UNIDAD, 40, false, LocalDate.now().plusMonths(10), arroz)));

    repository.save(donacion("Bolsones de arroz y legumbres", arroz, carlos, comedor, 6, ASIGNACION_REALIZADA, null,
        bien("Arroz integral", Unidad.KILOGRAMO, 25, false, LocalDate.now().plusMonths(8), arroz),
        bien("Lentejas secas", Unidad.KILOGRAMO, 10, false, LocalDate.now().plusMonths(12), arroz)));

    repository.save(donacion("Fideos secos surtidos", fideos, juan, merendero, 9, LISTA_PARA_ENTREGAR, null,
        conFoto(bien("Fideos tirabuzón 500 g", Unidad.UNIDAD, 60, false, LocalDate.now().plusMonths(6), fideos), FOTO_FIDEOS),
        bien("Fideos mostachol 500 g", Unidad.UNIDAD, 45, false, LocalDate.now().plusMonths(6), fideos),
        conFoto(bien("Salsa de tomate", Unidad.GRAMO, 3500, false, LocalDate.now().plusMonths(4), fideos), FOTO_TOMATE)));

    repository.save(donacion("Fideos para merendero del barrio", fideos, carlos, merendero, 15, EN_TRASLADO, null,
        conFoto(bien("Fideos guiseros", Unidad.KILOGRAMO, 12, false, LocalDate.now().plusMonths(5), fideos), FOTO_FIDEOS)));

    repository.save(donacion("Donación de arroz para escuela rural", arroz, juan, escuela, 25, ENTREGADA,
        "Recibido por la directora de la escuela",
        bien("Arroz doble carolina", Unidad.KILOGRAMO, 50, false, LocalDate.now().plusMonths(9), arroz)));

    repository.save(donacion("Arroz y fideos para el comedor", arroz, carlos, comedor, 18, ENTREGADA,
        "Recibido por la coordinadora del comedor",
        bien("Arroz largo fino", Unidad.KILOGRAMO, 20, false, LocalDate.now().plusMonths(9), arroz),
        conFoto(bien("Fideos spaghetti 500 g", Unidad.UNIDAD, 40, false, LocalDate.now().plusMonths(6), fideos), FOTO_FIDEOS)));

    repository.save(donacion("Fideos para la red de comedores del norte", fideos, juan, redNorte, 33, ENTREGADA, null,
        conFoto(bien("Fideos codito", Unidad.KILOGRAMO, 35, false, LocalDate.now().plusMonths(7), fideos), FOTO_FIDEOS)));

    repository.save(donacion("Fideos al huevo", fideos, carlos, null, 45, VENCIDA,
        "Superó la fecha de vencimiento antes de ser asignada",
        bien("Fideos al huevo 250 g", Unidad.UNIDAD, 30, false, LocalDate.now().minusDays(5), fideos)));

    repository.save(donacion("Arroz para familias evacuadas por inundación", arroz, juan, hogar, 70, ENTREGA_FALLIDA,
        "El camino al barrio estaba cortado, se reprogramará la entrega",
        bien("Arroz parboil", Unidad.KILOGRAMO, 30, false, LocalDate.now().plusMonths(7), arroz)));

    // ROPA
    repository.save(donacion("Camisas de vestir talle M y L", camisa, carlos, null, 1, EN_DEPOSITO, null,
        bien("Camisas blancas de vestir", Unidad.UNIDAD, 15, true, null, camisa)));

    // La palabra "campera" solo aparece en los bienes, para probar la búsqueda dentro de los bienes
    repository.save(donacion("Kit de abrigo para invierno", camisa, juan, redNorte, 4, ASIGNACION_REALIZADA, null,
        bien("Camperas polar talle adulto", Unidad.UNIDAD, 20, true, null, camisa),
        bien("Camisas de franela", Unidad.UNIDAD, 18, true, null, camisa),
        bien("Bufanda tejida", Unidad.UNIDAD, 1, false, null, camisa)));

    repository.save(donacion("Pantalones de jean para adolescentes", pantalones, carlos, centroCordoba, 12, LISTA_PARA_ENTREGAR, null,
        bien("Jeans talle 14 a 16", Unidad.UNIDAD, 25, true, null, pantalones)));

    repository.save(donacion("Ropa escolar: pantalones de gimnasia y camisas blancas para el inicio de clases en el barrio Los Pinos",
        pantalones, juan, escuela, 20, EN_TRASLADO, null,
        bien("Pantalones de gimnasia azules", Unidad.UNIDAD, 40, false, null, pantalones),
        bien("Camisas blancas de colegio", Unidad.UNIDAD, 40, false, null, camisa)));

    repository.save(donacion("Pantalones de trabajo", pantalones, carlos, centroCordoba, 40, ENTREGADA,
        "Entregados en el centro comunitario",
        bien("Pantalones cargo", Unidad.UNIDAD, 10, true, null, pantalones)));

    repository.save(donacion("Camisas de abrigo para el hogar", camisa, juan, hogar, 55, ENTREGADA, null,
        bien("Camisas de franela talle adulto", Unidad.UNIDAD, 30, true, null, camisa)));

    repository.save(donacion("Camisas para entrevistas laborales", camisa, juan, merendero, 90, ENTREGA_FALLIDA,
        "La entidad no se encontraba en el horario acordado",
        bien("Camisas celestes", Unidad.UNIDAD, 8, false, null, camisa)));

    repository.save(donacion("Pantalón único de abrigo", pantalones, carlos, merendero, 120, ENTREGADA, null,
        bien("Pantalón térmico", Unidad.UNIDAD, 1, true, null, pantalones)));

    // DONACIONES DE PERSONAS JURIDICAS
    List<PersonaJuridica> juridicas = personaJuridicaRepository.findAll();
    PersonaJuridica mercadoLibre = juridicas.get(0);
    PersonaJuridica fundacion = juridicas.get(1);

    repository.save(deJuridica(mercadoLibre, donacion("Uniformes de depósito en desuso", pantalones, null, centroCordoba,
        30, ENTREGADA, null,
        bien("Pantalones de trabajo grises", Unidad.UNIDAD, 50, true, null, pantalones),
        bien("Camisas de trabajo azules", Unidad.UNIDAD, 50, true, null, camisa))));

    repository.save(deJuridica(mercadoLibre, donacion("Fideos de la campaña solidaria de fin de mes", fideos, null, null,
        3, EN_DEPOSITO, null,
        bien("Fideos spaghetti 500 g", Unidad.UNIDAD, 120, false, LocalDate.now().plusMonths(9), fideos))));

    repository.save(deJuridica(fundacion, donacion("Arroz para la red de comedores", arroz, null, redNorte,
        8, EN_TRASLADO, null,
        bien("Arroz largo fino 1 kg", Unidad.UNIDAD, 200, false, LocalDate.now().plusMonths(11), arroz))));
  }

  private Donacion deJuridica(PersonaJuridica donante, Donacion donacion) {
    donacion.setDonanteJuridico(donante);
    return donacion;
  }

  private SubCategoria subCategoria(String nombre) {
    return subCategoriaRepository.findAll()
        .stream()
        .filter(s -> s.getNombre().equals(nombre))
        .findFirst()
        .orElseThrow();
  }

  private EntidadBeneficiaria entidad(String razonSocial) {
    return entidadRepository.findAll()
        .stream()
        .filter(e -> e.getRazonSocial().equals(razonSocial))
        .findFirst()
        .orElseThrow();
  }

  static Donacion donacion(String descripcion, SubCategoria subCategoria, PersonaHumana donante,
                            EntidadBeneficiaria entidadAsignada, int diasAtras,
                            EstadoDonacion estadoFinal, String observacionFinal, Bien... bienes) {
    LocalDateTime fechaCreacion = LocalDateTime.now().minusDays(diasAtras).withHour(10).withMinute(0).withSecond(0).withNano(0);

    Donacion donacion = new Donacion();
    donacion.setDescripcion(descripcion);
    donacion.setSubCategoria(subCategoria);
    donacion.setDonanteHumano(donante);
    donacion.setEntidadAsignada(entidadAsignada);
    donacion.setFechaCreacion(fechaCreacion);
    donacion.setEstado(estadoFinal);
    donacion.setHistorialEstados(historial(estadoFinal, observacionFinal, fechaCreacion));
    donacion.setFechaUltimaModificacion(donacion.getHistorialEstados().getLast().getFechaCambio());

    List<Bien> listaBienes = new ArrayList<>(List.of(bienes));
    listaBienes.forEach(bien -> bien.setDonacion(donacion));
    donacion.setBienes(listaBienes);

    return donacion;
  }

  private Bien conFoto(Bien bien, String link) {
    bien.setFoto(new Foto(link, bien.getDescripcion(), null, "svg", LocalDateTime.now()));
    return bien;
  }

  static Bien bien(String descripcion, Unidad unidad, int cantidad, boolean estaUsado,
                    LocalDate fechaVencimiento, SubCategoria subCategoria) {
    Bien bien = new Bien(descripcion, unidad, cantidad);
    bien.setEstaUsado(estaUsado);
    bien.setFechaVencimiento(fechaVencimiento);
    bien.setSubCategoria(subCategoria);
    return bien;
  }


  // Recorrido de estados desde EN_DEPOSITO hasta ENTREGADA, un cambio por dia.
  private static List<HistorialEstadoDonacion> historial(EstadoDonacion estadoFinal, String observacionFinal,
                                                  LocalDateTime fechaCreacion) {
    List<EstadoDonacion> recorrido = switch (estadoFinal) {
      case EN_DEPOSITO -> List.of(EN_DEPOSITO);
      case ASIGNACION_REALIZADA -> List.of(EN_DEPOSITO, ASIGNACION_REALIZADA);
      case LISTA_PARA_ENTREGAR -> List.of(EN_DEPOSITO, ASIGNACION_REALIZADA, LISTA_PARA_ENTREGAR);
      case EN_TRASLADO -> List.of(EN_DEPOSITO, ASIGNACION_REALIZADA, LISTA_PARA_ENTREGAR, EN_TRASLADO);
      case ENTREGADA -> List.of(EN_DEPOSITO, ASIGNACION_REALIZADA, LISTA_PARA_ENTREGAR, EN_TRASLADO, ENTREGADA);
      case ENTREGA_FALLIDA -> List.of(EN_DEPOSITO, ASIGNACION_REALIZADA, LISTA_PARA_ENTREGAR, EN_TRASLADO, ENTREGA_FALLIDA);
      case VENCIDA -> List.of(EN_DEPOSITO, VENCIDA);
    };

    List<HistorialEstadoDonacion> historial = new ArrayList<>();
    for (int i = 0; i < recorrido.size(); i++) {
      EstadoDonacion anterior = i == 0 ? null : recorrido.get(i - 1);
      String observacion = i == recorrido.size() - 1 ? observacionFinal : null;
      historial.add(new HistorialEstadoDonacion(anterior, recorrido.get(i), fechaCreacion.plusDays(i), observacion, "Seeder"));
    }
    return historial;
  }
}