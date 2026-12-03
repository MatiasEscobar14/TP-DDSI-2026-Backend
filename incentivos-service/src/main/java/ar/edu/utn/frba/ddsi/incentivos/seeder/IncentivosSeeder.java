package ar.edu.utn.frba.ddsi.incentivos.seeder;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.TipoMision;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.progreso.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.progresoCategoria.Colaborador;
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
    private final ProgresoMisionFactory progresoMisionFactory;

    @Override
    @Transactional
    public void run(String... args) {
        // Datos de demostracion: cargar solo sobre una base vacia.
        // Ante una carga parcial, conservar los datos y no recrear misiones ni progresos.
        if (donanteRepository.count() > 0
                || categoriasRepository.count() > 0
                || subcategoriasRepository.count() > 0
                || misionRepository.count() > 0
                || registroDonacionesRepository.count() > 0) {
            log.info("Seeder de Incentivos omitido: existen datos previos");
            return;
        }

        // 1. Catálogos
        Categoria ropa = new Categoria();
        ropa.setId(1);
        ropa.setNombre("Ropa");
        ropa = categoriasRepository.save(ropa);

        Subcategoria camisas = new Subcategoria();
        camisas.setId(1L);
        camisas.setNombre("Camisa");
        camisas.setCategoria(ropa);
        camisas = subcategoriasRepository.save(camisas);

        Subcategoria pantalones = new Subcategoria();
        pantalones.setId(2L);
        pantalones.setNombre("Pantalones");
        pantalones.setCategoria(ropa);
        pantalones = subcategoriasRepository.save(pantalones);

        Categoria alimentos = new Categoria();
        alimentos.setId(2);
        alimentos.setNombre("Alimentos");
        alimentos = categoriasRepository.save(alimentos);

        Subcategoria arroz = new Subcategoria();
        arroz.setId(3L);
        arroz.setNombre("Arroz");
        arroz.setCategoria(alimentos);
        arroz = subcategoriasRepository.save(arroz);

        Subcategoria fideos = new Subcategoria();
        fideos.setId(4L);
        fideos.setNombre("Fideos");
        fideos.setCategoria(alimentos);
        fideos = subcategoriasRepository.save(fideos);

        // 2. Misiones
        misionRepository.saveAll(List.of(
                crearMision("Donador hábil", TipoMision.HABIL_DONADOR,
                        1, 1, "Hábil", "1 bien en una donación"),
                crearMision("Primera donación", TipoMision.DONACIONES_EXITOSAS,
                        1, 4, "Primer paso", "Tu primera donación entregada"),
                crearMision("Donador constante", TipoMision.RACHA,
                        3, 2, "Constante", "3 meses seguidos donando"),
                crearMision("Donador completo", TipoMision.COMPLETITUD,
                        3, 3, "Completo", "Donaste en 3 categorías")
        ));

        List<Mision> misiones = misionRepository.findAll();

        // 3. Donantes: ID = ID de usuario
        Donante juan = crearDonante(1L, "Juan Perez", misiones);
        Donante carlos = crearDonante(2L, "Carlos Gomez", misiones);

        juan = donanteRepository.save(juan);
        carlos = donanteRepository.save(carlos);


        // 4. Donaciones de Juan, replicadas desde Donaciones
        List<Donacion> donacionesJuan = new ArrayList<>();

        donacionesJuan.add(crearDonacion(
                1L, juan, arroz, LocalDateTime.now().minusDays(2)
                        .withHour(10).withMinute(0).withSecond(0).withNano(0),
                false,
                new Bien(1L, "Paquetes de arroz largo fino 1 kg")
        ));

        donacionesJuan.add(crearDonacion(
                2L, juan, fideos, LocalDateTime.now().minusDays(9)
                        .withHour(10).withMinute(0).withSecond(0).withNano(0),
                false,
                new Bien(2L, "Fideos tirabuzón 500 g"),
                new Bien(3L, "Fideos mostachol 500 g"),
                new Bien(4L, "Salsa de tomate")
        ));

        donacionesJuan.add(crearDonacion(
                3L, juan, arroz, LocalDateTime.now().minusDays(25)
                        .withHour(10).withMinute(0).withSecond(0).withNano(0),
                true,
                new Bien(5L, "Arroz doble carolina")
        ));

        donacionesJuan.add(crearDonacion(
                4L, juan, fideos, LocalDateTime.now().minusDays(33)
                        .withHour(10).withMinute(0).withSecond(0).withNano(0),
                true,
                new Bien(6L, "Fideos codito")
        ));

        donacionesJuan.add(crearDonacion(
                5L, juan, arroz, LocalDateTime.now().minusDays(70)
                        .withHour(10).withMinute(0).withSecond(0).withNano(0),
                false,
                new Bien(7L, "Arroz parboil")
        ));

        donacionesJuan.add(crearDonacion(
                6L, juan, camisas, LocalDateTime.now().minusDays(4)
                        .withHour(10).withMinute(0).withSecond(0).withNano(0),
                false,
                new Bien(8L, "Camperas polar talle adulto"),
                new Bien(9L, "Camisas de franela"),
                new Bien(10L, "Bufanda tejida")
        ));

        donacionesJuan.add(crearDonacion(
                7L, juan, pantalones, LocalDateTime.now().minusDays(20)
                        .withHour(10).withMinute(0).withSecond(0).withNano(0),
                false,
                new Bien(11L, "Pantalones de gimnasia azules"),
                new Bien(12L, "Camisas blancas de colegio")
        ));

        donacionesJuan.add(crearDonacion(
                8L, juan, camisas, LocalDateTime.now().minusDays(55)
                        .withHour(10).withMinute(0).withSecond(0).withNano(0),
                true,
                new Bien(13L, "Camisas de franela talle adulto")
        ));

        donacionesJuan.add(crearDonacion(
                9L, juan, camisas, LocalDateTime.now().minusDays(90)
                        .withHour(10).withMinute(0).withSecond(0).withNano(0),
                false,
                new Bien(14L, "Camisas celestes")
        ));

        // 5. Donaciones de Carlos, replicadas desde Donaciones
        List<Donacion> donacionesCarlos = new ArrayList<>();

        donacionesCarlos.add(crearDonacion(
                10L, carlos, arroz, LocalDateTime.now().minusDays(6)
                        .withHour(10).withMinute(0).withSecond(0).withNano(0),
                false,
                new Bien(15L, "Arroz integral"),
                new Bien(16L, "Lentejas secas")
        ));

        donacionesCarlos.add(crearDonacion(
                11L, carlos, fideos, LocalDateTime.now().minusDays(15)
                        .withHour(10).withMinute(0).withSecond(0).withNano(0),
                false,
                new Bien(17L, "Fideos guiseros")
        ));

        donacionesCarlos.add(crearDonacion(
                12L, carlos, arroz, LocalDateTime.now().minusDays(18)
                        .withHour(10).withMinute(0).withSecond(0).withNano(0),
                true,
                new Bien(18L, "Arroz largo fino"),
                new Bien(19L, "Fideos spaghetti 500 g")
        ));

        donacionesCarlos.add(crearDonacion(
                13L, carlos, fideos, LocalDateTime.now().minusDays(45)
                        .withHour(10).withMinute(0).withSecond(0).withNano(0),
                false,
                new Bien(20L, "Fideos al huevo 250 g")
        ));

        donacionesCarlos.add(crearDonacion(
                14L, carlos, camisas, LocalDateTime.now().minusDays(1)
                        .withHour(10).withMinute(0).withSecond(0).withNano(0),
                false,
                new Bien(21L, "Camisas blancas de vestir")
        ));

        donacionesCarlos.add(crearDonacion(
                15L, carlos, pantalones, LocalDateTime.now().minusDays(12)
                        .withHour(10).withMinute(0).withSecond(0).withNano(0),
                false,
                new Bien(22L, "Jeans talle 14 a 16")
        ));

        donacionesCarlos.add(crearDonacion(
                16L, carlos, pantalones, LocalDateTime.now().minusDays(40)
                        .withHour(10).withMinute(0).withSecond(0).withNano(0),
                true,
                new Bien(23L, "Pantalones cargo")
        ));

        donacionesCarlos.add(crearDonacion(
                17L, carlos, pantalones, LocalDateTime.now().minusDays(120)
                        .withHour(10).withMinute(0).withSecond(0).withNano(0),
                true,
                new Bien(24L, "Pantalón térmico")
        ));

        // 6. Registros de donación por donante
        RegistroDonacion registroJuan = new RegistroDonacion();
        registroJuan.setId(1L);
        registroJuan.setDonante(juan);
        registroJuan.setDonaciones(donacionesJuan);
        registroDonacionesRepository.save(registroJuan);

        RegistroDonacion registroCarlos = new RegistroDonacion();
        registroCarlos.setId(2L);
        registroCarlos.setDonante(carlos);
        registroCarlos.setDonaciones(donacionesCarlos);
        registroDonacionesRepository.save(registroCarlos);

        log.info("Carga inicial de Incentivos preparada; pendiente de confirmar la transaccion");
    }

    private Donante crearDonante(Long id, String nombre, List<Mision> misiones) {
        Donante donante = new Donante(id, new Colaborador());
        donante.setNombre(nombre);

        for (Mision mision : misiones) {
            donante.getProgresosMisiones()
                    .add(progresoMisionFactory.crear(donante, mision));
        }

        return donante;
    }

    private Donacion crearDonacion(
            Long id,
            Donante donante,
            Subcategoria subcategoria,
            LocalDateTime fecha,
            boolean entregadaExitosamente,
            Bien... bienes
    ) {
        Donacion donacion = new Donacion(id, donante, fecha);
        donacion.setSubcategoria(subcategoria);
        donacion.setEntregadaExitosamente(entregadaExitosamente);
        donacion.setBienes(new ArrayList<>(List.of(bienes)));

        donante.agregarDonacion(donacion);

        return donacion;
    }

    private Mision crearMision(
            String nombre,
            TipoMision tipo,
            int cantidad,
            int orden,
            String nombreInsignia,
            String descripcionInsignia
    ) {
        Mision mision = new Mision();
        mision.setNombre(nombre);
        mision.setTipo(tipo);
        mision.setCantidadNecesaria(cantidad);
        mision.setOrden(orden);
        mision.setNombreInsignia(nombreInsignia);
        mision.setDescripcionInsignia(descripcionInsignia);
        return mision;
    }
}
