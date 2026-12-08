package ar.edu.utn.frba.ddsi.incentivos.seeder;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.TipoMision;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.progresoCategoria.Colaborador;
import ar.edu.utn.frba.ddsi.incentivos.models.enums.TipoContacto;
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

import java.time.LocalDateTime;
import java.time.Clock;
import ar.edu.utn.frba.ddsi.incentivos.models.analitica.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.progreso.*;
import ar.edu.utn.frba.ddsi.incentivos.repositories.analitica.IRankingMensualRepository;
import java.util.ArrayList;
import java.util.List;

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
        // No sobrescribir progresos ni inferir una migración sobre una base existente.
        if (donanteRepository.count() > 0 || categoriasRepository.count() > 0
                || subcategoriasRepository.count() > 0 || misionRepository.count() > 0
                || registroDonacionesRepository.count() > 0 || rankingRepository.count() > 0) {
            log.info("Seeder de Incentivos omitido: existen datos previos");
            return;
        }
        Categoria ropa = categoriasRepository.save(new Categoria(1L, "Ropa"));
        Categoria alimentos = categoriasRepository.save(new Categoria(2L, "Alimentos"));
        Subcategoria camisas = subcategoriasRepository.save(new Subcategoria(1L, "Camisa", ropa));
        subcategoriasRepository.save(new Subcategoria(2L, "Pantalones", ropa));
        Subcategoria arroz = subcategoriasRepository.save(new Subcategoria(3L, "Arroz", alimentos));
        subcategoriasRepository.save(new Subcategoria(4L, "Fideos", alimentos));

        List<Mision> catalogo = new ArrayList<>();
        agregarMisiones(catalogo, "Colaborador", 10, 1, 2);
        agregarMisiones(catalogo, "Sostenedor", 25, 3, 3);
        agregarMisiones(catalogo, "Transformador", 50, 5, 6);
        catalogo = misionRepository.saveAll(catalogo);

        // IDs de PersonaHumana en Donaciones, no IDs de usuario de Autenticación.
        Donante juan = crearDonante(1L, 2L, "Juan Perez", "juan@gmail.com", catalogo);
        Donante carlos = crearDonante(2L, 3L, "Carlos Gomez", "carlos@gmail.com", catalogo);
        juan = donanteRepository.save(juan);
        carlos = donanteRepository.save(carlos);

        // Historia exclusiva de la demo: IDs negativos no colisionan con la integración.
        LocalDateTime mesActual = LocalDateTime.now(reloj).toLocalDate().withDayOfMonth(1).atStartOfDay();
        LocalDateTime anterior = mesActual.minusMonths(1);
        registrarDemo(-1L, juan, catalogo, mesActual.minusMonths(2).plusDays(1), arroz, 11);
        RegistroDonacion alimentosJuan = registrarDemo(-2L, juan, catalogo, anterior, arroz, 1);
        RegistroDonacion ropaJuan = registrarDemo(-3L, juan, catalogo, anterior.plusDays(1), camisas, 1);
        entregarDemo(alimentosJuan, 1L, anterior.plusDays(2), catalogo);
        entregarDemo(ropaJuan, 2L, anterior.plusDays(3), catalogo);
        registrarDemo(-4L, juan, catalogo, anterior.plusDays(4), arroz, 1);
        // Juan continúa a una donación este mes de completar su racha y ascender.

        LocalDateTime antiguo = mesActual.minusMonths(3);
        registrarDemo(-5L, carlos, catalogo, antiguo, arroz, 11);
        registrarDemo(-6L, carlos, catalogo, antiguo.plusDays(1), arroz, 1);
        RegistroDonacion ropaCarlos = registrarDemo(-7L, carlos, catalogo, antiguo.plusDays(2), camisas, 1);
        entregarDemo(ropaCarlos, 1L, antiguo.plusDays(3), catalogo);
        registrarDemo(-8L, carlos, catalogo, antiguo.plusDays(4), arroz, 1);
        LocalDateTime cierreRacha = antiguo.plusMonths(1).plusDays(4);
        registrarDemo(-9L, carlos, catalogo, cierreRacha, camisas, 1);
        // La racha histórica se cumplió entonces; no evaluar esa simulación con el reloj de hoy.
        ProgresoRacha racha = (ProgresoRacha) carlos.obtenerProgresoMisionActual();
        racha.setRachaActual(2);
        racha.setProgresoActual(2);
        racha.setUltimoMes(cierreRacha.getMonthValue());
        racha.setUltimoAnio(cierreRacha.getYear());
        racha.completar();
        fecharCumplimiento(racha, cierreRacha);
        carlos.inicializarMisiones(catalogo);
        // Conserva el escenario de progreso parcial, ahora como Sostenedor (5 de 26).
        registrarDemo(-10L, carlos, catalogo, LocalDateTime.now(reloj), arroz, 5);

        for (int mesesAtras = 3; mesesAtras >= 1; mesesAtras--) {
            Periodo periodo = Periodo.de(mesActual.minusMonths(mesesAtras).toLocalDate());
            List<ActividadMensualDonante> actividad = List.of(juan, carlos).stream()
                    .map(d -> new ActividadMensualDonante(d.getId(), d.getNombre(),
                            d.getProgresosMisiones().stream().filter(ProgresoMision::isCompletada)
                                    .filter(m -> periodo.contiene(m.getFechaCompletada())).count())).toList();
            rankingRepository.save(RankingMensual.generar(periodo, actividad, periodo.finExclusivo()));
        }
        // Son logros históricos precargados; no reenviar notificaciones al iniciar.
        juan.obtenerYLimpiarEventos();
        carlos.obtenerYLimpiarEventos();
        log.info("Demo Incentivos: racha de Juan 1/2, progreso de Carlos 5/26 y tres rankings históricos");
    }

    private void entregarDemo(RegistroDonacion registro, Long entidad, LocalDateTime fecha, List<Mision> catalogo) {
        Donante donante = registro.getDonante();
        ProgresoMision actual = donante.obtenerProgresoMisionActual();
        Donacion donacion = registro.getDonaciones().getFirst();
        if (actual != null && actual.getFechaInicio().isAfter(fecha)) actual.setFechaInicio(fecha);
        donacion.aplicarEstadoConfirmado("ENTREGADA", 2L, entidad, fecha);
        donante.procesarDonacionEntregada(donacion);
        if (actual != null && actual.isCompletada()) fecharCumplimiento(actual, fecha);
        donante.inicializarMisiones(catalogo);
    }

    private void fecharCumplimiento(ProgresoMision progreso, LocalDateTime fecha) {
        progreso.setFechaCompletada(fecha);
        if (progreso.getFechaInicio().isAfter(fecha)) progreso.setFechaInicio(fecha);
        progreso.getInsignia().setFechaOtorgamiento(fecha.toLocalDate());
    }

    private void agregarMisiones(List<Mision> catalogo, String categoria, int bienes, int exitosas, int meses) {
        catalogo.add(mision(categoria, "Hábil Donador", TipoMision.HABIL_DONADOR, bienes, 1,
                "Superaste " + bienes + " unidades en un registro de donación"));
        catalogo.add(mision(categoria, "Completitud", TipoMision.COMPLETITUD, 2, 2,
                "Donaste en las dos categorías de bienes del catálogo"));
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

    private RegistroDonacion registrarDemo(Long id, Donante donante, List<Mision> catalogo,
                                           LocalDateTime fecha, Subcategoria subcategoria, int cantidad) {
        Donacion donacion = new Donacion(id, donante, fecha);
        donacion.setSubcategoria(subcategoria);
        donacion.setEstado("EN_DEPOSITO");
        donacion.setVersionEstado(1L);
        donacion.agregarBien(new Bien(id, "Bien de demostración de gamificación", cantidad));
        RegistroDonacion registro = new RegistroDonacion(id, donante, new ArrayList<>(List.of(donacion)));
        ProgresoMision actual = donante.obtenerProgresoMisionActual();
        if (actual != null && actual.getFechaInicio().isAfter(fecha)) actual.setFechaInicio(fecha);
        donante.procesarRegistroDonacion(registro);
        if (actual != null && actual.isCompletada()) fecharCumplimiento(actual, fecha);
        donante.inicializarMisiones(catalogo);
        return registroDonacionesRepository.save(registro);
    }
}
