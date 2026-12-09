package ar.edu.utn.frba.ddsi.incentivos.seeder;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.TipoMision;
import ar.edu.utn.frba.ddsi.incentivos.repositories.categorias.ICategoriasRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.donaciones.IRegistroDonacionesRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.donante.IDonanteRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.misiones.IMisionesRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.subcategorias.ISubcategoriasRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.progresoCategoria.Colaborador;
import ar.edu.utn.frba.ddsi.incentivos.models.enums.TipoContacto;
import java.time.Clock;
import ar.edu.utn.frba.ddsi.incentivos.repositories.analitica.IRankingMensualRepository;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.YearMonth;
import java.util.Map;
import java.util.HashMap;
import java.util.Comparator;
import ar.edu.utn.frba.ddsi.incentivos.models.analitica.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.progreso.*;

@Component
@RequiredArgsConstructor
@Slf4j
public class IncentivosSeeder implements CommandLineRunner {
    private final ICategoriasRepository categoriasRepository;
    private final ISubcategoriasRepository subcategoriasRepository;
    private final IMisionesRepository misionRepository;
    private final IDonanteRepository donanteRepository;
    private final IRegistroDonacionesRepository registroDonacionesRepository;
    private final IRankingMensualRepository rankingRepository;
    private final Clock reloj;

    @Override
    @Transactional
    public void run(String... args) {
        if (donanteRepository.count() > 0 || categoriasRepository.count() > 0
                || subcategoriasRepository.count() > 0 || misionRepository.count() > 0
                || registroDonacionesRepository.count() > 0 || rankingRepository.count() > 0) {
            log.info("Seeder de Incentivos omitido: existen datos previos");
            return;
        }

        Categoria ropa = categoriasRepository.save(new Categoria(1L, "Ropa"));
        Categoria alimentos = categoriasRepository.save(new Categoria(2L, "Alimentos"));
        Categoria conservas = categoriasRepository.save(new Categoria(3L, "Conservas"));
        Categoria muebles = categoriasRepository.save(new Categoria(4L, "Muebles"));
        Map<Long, Subcategoria> subs = new HashMap<>();
        subs.put(1L, subcategoriasRepository.save(new Subcategoria(1L, "Camisa", ropa)));
        subs.put(2L, subcategoriasRepository.save(new Subcategoria(2L, "Pantalones", ropa)));
        subs.put(3L, subcategoriasRepository.save(new Subcategoria(3L, "Arroz", alimentos)));
        subs.put(4L, subcategoriasRepository.save(new Subcategoria(4L, "Fideos", alimentos)));
        subs.put(5L, subcategoriasRepository.save(new Subcategoria(5L, "Lentejas", alimentos)));
        subs.put(6L, subcategoriasRepository.save(new Subcategoria(6L, "Latas de conserva", conservas)));
        subs.put(7L, subcategoriasRepository.save(new Subcategoria(7L, "Sillas", muebles)));
        subs.put(8L, subcategoriasRepository.save(new Subcategoria(8L, "Mesas", muebles)));

        List<Mision> catalogo = new ArrayList<>();
        agregarMisiones(catalogo, "Colaborador", 10, 1, 2);
        agregarMisiones(catalogo, "Sostenedor", 25, 3, 3);
        agregarMisiones(catalogo, "Transformador", 50, 5, 6);
        catalogo = misionRepository.saveAll(catalogo);

        Map<Long, Donante> donantes = new HashMap<>();
        donantes.put(1L, donanteRepository.save(crearDonante(1L, 2L, "Juan Perez", "juan@gmail.com", catalogo)));
        donantes.put(2L, donanteRepository.save(crearDonante(2L, 3L, "Carlos Gomez", "carlos@gmail.com", catalogo)));
        donantes.put(3L, donanteRepository.save(crearDonante(3L, 14L, "Donante F1", "f1-donante@donatrack.test", catalogo)));
        donantes.put(4L, donanteRepository.save(crearDonante(4L, 15L, "Donante F3", "f3-donante@donatrack.test", catalogo)));
        donantes.put(5L, donanteRepository.save(crearDonante(5L, 16L, "Donante F4", "f4-donante@donatrack.test", catalogo)));
        donantes.put(6L, donanteRepository.save(crearDonante(6L, 17L, "Donante F5", "f5-donante@donatrack.test", catalogo)));
        donantes.put(7L, donanteRepository.save(crearDonante(7L, 18L, "Donante F5B", "f5b-donante@donatrack.test", catalogo)));
        donantes.put(8L, donanteRepository.save(crearDonante(8L, 19L, "Donante F6", "f6-donante@donatrack.test", catalogo)));
        donantes.put(9L, donanteRepository.save(crearDonante(9L, 20L, "Donante F7", "f7-donante@donatrack.test", catalogo)));
        donantes.put(10L, donanteRepository.save(crearDonante(10L, 21L, "Donante ERROR1", "error1-donante@donatrack.test", catalogo)));
        donantes.put(11L, donanteRepository.save(crearDonante(11L, 22L, "Donante ERROR2", "error2-donante@donatrack.test", catalogo)));
        donantes.put(12L, donanteRepository.save(crearDonante(12L, 23L, "Donante ERROR3", "error3-donante@donatrack.test", catalogo)));
        donantes.put(13L, donanteRepository.save(crearDonante(13L, 24L, "Donante RESILIENCIA", "resiliencia-donante@donatrack.test", catalogo)));

        // IDs positivos verificados al persistir los mismos registros en DonacionSeeder/Flujo5Seeder.
        var hoy = LocalDate.now(ZoneId.of("America/Argentina/Buenos_Aires")).atStartOfDay();
        var mes = hoy.withDayOfMonth(1);
        List<Aporte> aportes = List.of(
            new Aporte(1L, 5L, null, 5L, "Lentejas", "F4-01", 20, "EN_DEPOSITO", hoy.minusDays(1)),
            new Aporte(2L, 8L, 12L, 3L, "Arroz", "F6-01", 10, "EN_TRASLADO", hoy.minusDays(1)),
            new Aporte(3L, 12L, 17L, 3L, "Arroz", "ERROR3-01", 10, "EN_TRASLADO", hoy.minusDays(1)),
            new Aporte(4L, 13L, 18L, 3L, "Arroz", "RESILIENCIA-01", 10, "EN_TRASLADO", hoy.minusDays(1)),
            new Aporte(5L, 9L, 13L, 7L, "Sillas", "F7-PARCIAL", 6, "ENTREGADA", hoy.minusDays(2)),
            new Aporte(6L, 9L, 13L, 8L, "Mesas", "F7-COMPLETA", 1, "ENTREGADA", hoy.minusDays(3)),
            new Aporte(7L, 9L, 13L, 4L, "Fideos", "F7-RECURRENTE", 100, "ENTREGADA", hoy.minusDays(8)),
            new Aporte(8L, 1L, 14L, 3L, "Arroz", "F8-JUAN-HABIL", 11, "ENTREGADA", mes.minusMonths(2).plusDays(1)),
            new Aporte(9L, 1L, 14L, 3L, "Arroz", "F8-JUAN-ALIMENTOS", 1, "ENTREGADA", mes.minusMonths(1).plusDays(1)),
            new Aporte(10L, 1L, 15L, 1L, "Camisa", "F8-JUAN-ROPA", 1, "ENTREGADA", mes.minusMonths(1).plusDays(2)),
            new Aporte(11L, 1L, 14L, 3L, "Arroz", "F8-JUAN-RACHA", 1, "ENTREGADA", mes.minusMonths(1).plusDays(4)),
            new Aporte(12L, 2L, 14L, 3L, "Arroz", "F8-CARLOS-HABIL", 11, "ENTREGADA", mes.minusMonths(4).plusDays(1)),
            new Aporte(13L, 2L, 14L, 3L, "Arroz", "F8-CARLOS-ALIMENTOS", 1, "ENTREGADA", mes.minusMonths(4).plusDays(2)),
            new Aporte(14L, 2L, 15L, 1L, "Camisa", "F8-CARLOS-ROPA", 1, "ENTREGADA", mes.minusMonths(4).plusDays(3)),
            new Aporte(15L, 2L, 14L, 3L, "Arroz", "F8-CARLOS-RACHA-1", 1, "ENTREGADA", mes.minusMonths(4).plusDays(5)),
            new Aporte(16L, 2L, 15L, 3L, "Arroz", "F8-CARLOS-RACHA-2", 1, "ENTREGADA", mes.minusMonths(3).plusDays(5)),
            new Aporte(17L, 2L, 14L, 3L, "Arroz", "F8-CARLOS-PARCIAL", 5, "ENTREGADA", hoy),
            new Aporte(18L, 6L, 10L, 3L, "Arroz", "Flujo 5 - Arroz para entrega 01", 300, "ASIGNACION_REALIZADA", hoy),
            new Aporte(19L, 7L, 10L, 3L, "Arroz", "Flujo 5 - Arroz para entrega 02", 300, "ASIGNACION_REALIZADA", hoy),
            new Aporte(20L, 6L, 10L, 3L, "Arroz", "Flujo 5 - Arroz para entrega 03", 300, "ASIGNACION_REALIZADA", hoy),
            new Aporte(21L, 7L, 11L, 3L, "Arroz", "Flujo 5 - Arroz para entrega 04", 300, "ASIGNACION_REALIZADA", hoy),
            new Aporte(22L, 6L, 11L, 3L, "Arroz", "Flujo 5 - Arroz para entrega 05", 300, "ASIGNACION_REALIZADA", hoy)
        );

        for (Aporte a : aportes.stream().sorted(Comparator.comparing(Aporte::fecha)
                .thenComparing(Aporte::id)).toList()) {
            Donante d = donantes.get(a.donante());
            Donacion donacion = new Donacion(a.id(), d, a.fecha());
            donacion.setSubcategoria(subs.get(a.subcategoria()));
            donacion.agregarBien(new Bien(a.id(), a.subNombre() + " - " + a.descripcion(), a.cantidad()));
            donacion.setEstado("EN_DEPOSITO");
            donacion.setVersionEstado(1L);
            RegistroDonacion registro = new RegistroDonacion(a.id(), d, new ArrayList<>(List.of(donacion)));

            ProgresoMision actual = d.obtenerProgresoMisionActual();
            if (actual != null && actual.getFechaInicio().isAfter(a.fecha())) actual.setFechaInicio(a.fecha());
            // Reproducir la racha según la fecha de cada donación histórica, no según el reloj actual.
            if (actual instanceof ProgresoRacha racha) reproducirRacha(racha, a.fecha());
            else d.procesarRegistroDonacion(registro);
            fechar(actual, a.fecha());
            d.inicializarMisiones(catalogo);

            if (!"EN_DEPOSITO".equals(a.estado())) {
                long version = switch (a.estado()) {
                    case "ASIGNACION_REALIZADA" -> 2L;
                    case "EN_TRASLADO" -> 4L;
                    case "ENTREGADA" -> 5L;
                    default -> throw new IllegalStateException("Estado de demo inválido");
                };
                boolean entregada = "ENTREGADA".equals(a.estado());
                donacion.aplicarEstadoConfirmado(a.estado(), version, a.entidad(),
                        entregada ? a.fecha().plusMinutes(2) : null);
                if (entregada) {
                    actual = d.obtenerProgresoMisionActual();
                    if (actual != null && actual.getFechaInicio().isAfter(a.fecha())) actual.setFechaInicio(a.fecha());
                    d.procesarDonacionEntregada(donacion);
                    fechar(actual, a.fecha().plusMinutes(2));
                    d.inicializarMisiones(catalogo);
                }
            }
            registroDonacionesRepository.save(registro);
        }
        donantes.values().forEach(d -> { d.actualizarVigencia(hoy.toLocalDate()); d.obtenerYLimpiarEventos(); });

        // Verificación inmediata del escenario de exposición.
        var juan = donantes.get(1L);
        var carlos = donantes.get(2L);
        var pendienteJuan = juan.obtenerProgresoMisionActual();
        var pendienteCarlos = carlos.obtenerProgresoMisionActual();
        if (!"Colaborador".equals(juan.getProgresoCategoria().getNombreCategoria())
                || !(pendienteJuan instanceof ProgresoRacha) || pendienteJuan.getProgresoActual() != 1
                || pendienteJuan.getObjetivo() != 2
                || !"Sostenedor".equals(carlos.getProgresoCategoria().getNombreCategoria())
                || !(pendienteCarlos instanceof ProgresoHabilDonador) || pendienteCarlos.getProgresoActual() != 5
                || pendienteCarlos.getObjetivo() != 26)
            throw new IllegalStateException("El escenario F8 no quedó con los progresos esperados");

        for (int atras = 4; atras >= 1; atras--) {
            Periodo periodo = Periodo.de(mes.minusMonths(atras).toLocalDate());
            var actividad = donantes.values().stream().map(d -> new ActividadMensualDonante(d.getId(), d.getNombre(),
                    d.getProgresosMisiones().stream().filter(ProgresoMision::isCompletada)
                            .filter(m -> periodo.contiene(m.getFechaCompletada())).count())).toList();
            rankingRepository.save(RankingMensual.generar(periodo, actividad, periodo.finExclusivo()));
        }
        donanteRepository.flush();
        log.info("Demo Incentivos: 22 registros reales, Juan Racha 1/2, Carlos Hábil Donador 5/26");
    }

    private record Aporte(Long id, Long donante, Long entidad, Long subcategoria, String subNombre,
                          String descripcion, int cantidad, String estado, LocalDateTime fecha) {}

    private void reproducirRacha(ProgresoRacha racha, LocalDateTime fecha) {
        var mes = java.time.YearMonth.from(fecha);
        var anterior = racha.getUltimoAnio() == null ? null : java.time.YearMonth.of(racha.getUltimoAnio(), racha.getUltimoMes());
        int cantidad = anterior == null ? 1 : mes.equals(anterior) ? racha.getRachaActual()
                : mes.equals(anterior.plusMonths(1)) ? racha.getRachaActual() + 1 : 1;
        racha.setRachaActual(cantidad); racha.setProgresoActual(cantidad);
        racha.setUltimoAnio(mes.getYear()); racha.setUltimoMes(mes.getMonthValue());
        if (racha.misionCompletada()) racha.completar();
    }
    private void fechar(ProgresoMision progreso, LocalDateTime fecha) {
        if (progreso != null && progreso.isCompletada()) {
            progreso.setFechaCompletada(fecha);
            progreso.getInsignia().setFechaOtorgamiento(fecha.toLocalDate());
        }
    }

    private void agregarMisiones(List<Mision> catalogo, String categoria, int bienes, int exitosas, int meses) {
        catalogo.add(mision(categoria, "Hábil Donador", TipoMision.HABIL_DONADOR, bienes, 1,
                "Superaste " + bienes + " unidades en un registro de donación"));
        catalogo.add(mision(categoria, "Completitud", TipoMision.COMPLETITUD, 2, 2,
                "Donaste en dos categorías de bienes distintas"));
        catalogo.add(mision(categoria, "Donaciones Exitosas", TipoMision.DONACIONES_EXITOSAS, exitosas, 3,
                "Lograste " + exitosas + " donaciones entregadas"));
        catalogo.add(mision(categoria, "Racha", TipoMision.RACHA, meses, 4,
                "Donaste durante " + meses + " meses consecutivos"));
    }

    private Mision mision(String categoria, String nombre, TipoMision tipo, int cantidad, int orden, String descripcion) {
        Mision m = new Mision(null, nombre + " - " + categoria, tipo, cantidad, orden,
                nombre + " - " + categoria, descripcion);
        m.setCategoriaDonante(categoria);
        return m;
    }

    private Donante crearDonante(Long id, Long usuarioId, String nombre, String correo, List<Mision> catalogo) {
        Donante d = new Donante(id, new Colaborador());
        d.setNombre(nombre);
        d.setUsuarioId(usuarioId);
        Contacto contacto = new Contacto(correo, TipoContacto.CORREO);
        contacto.setEsPredeterminado(true);
        d.getContactos().add(contacto);
        d.inicializarMisiones(catalogo);
        return d;
    }

}
