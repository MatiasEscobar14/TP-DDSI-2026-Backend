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
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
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
        if (donanteRepository.count() > 0) return; // evita sembrar dos veces

        // 1. Catálogos
        Categoria ropa = new Categoria();
        ropa.setId(1);
        ropa.setNombre("Ropa");
        ropa = categoriasRepository.save(ropa);

        Subcategoria remeras = new Subcategoria();
        remeras.setId(1L);
        remeras.setNombre("Remeras");
        remeras.setCategoria(ropa);
        remeras = subcategoriasRepository.save(remeras);

        // 2. Misiones (una por tipo, en orden)
        misionRepository.saveAll(List.of(
                crearMision("Primera donación", TipoMision.DONACIONES_EXITOSAS, 1, 1, "Primer paso", "Tu primera donación entregada"),
                crearMision("Donador constante", TipoMision.RACHA, 3, 2, "Constante", "3 meses seguidos donando"),
                crearMision("Donador completo", TipoMision.COMPLETITUD, 3, 3, "Completo", "Donaste en 3 categorías"),
                crearMision("Donador hábil", TipoMision.HABIL_DONADOR, 5, 4, "Hábil", "5 bienes en una donación")
        ));

        // 3. Donante con su categoría y un progreso por misión
        Donante donante = new Donante(1L, new Colaborador());
        donante.setNombre("Donante de prueba");

        for (Mision mision : misionRepository.findAll()) {
            donante.getProgresosMisiones().add(progresoMisionFactory.crear(donante, mision));
        }
        List<ProgresoMision> progresos = donante.getProgresosMisiones();
        marcarCompletada(progresos.get(0), LocalDateTime.now().minusMonths(2));
        marcarCompletada(progresos.get(1), LocalDateTime.now().minusMonths(1));
        donante = donanteRepository.save(donante);

        // 4. Registro con una donación y sus bienes
        Donacion donacion = new Donacion(1L, donante, LocalDateTime.now());
        donacion.setSubcategoria(remeras);
        donacion.agregarBien(new Bien(1L, "Remera talle M"));
        donacion.agregarBien(new Bien(2L, "Remera talle L"));

        RegistroDonacion registro = new RegistroDonacion();
        registro.setId(1L);
        registro.setDonante(donante);
        registro.setDonaciones(new ArrayList<>());
        registro.agregarDonacion(donacion);
        registroDonacionesRepository.save(registro);

        System.out.println("Seed cargado correctamente");
    }

    private Mision crearMision(String nombre, TipoMision tipo, int cantidad, int orden,
                               String nombreInsignia, String descripcionInsignia) {
        Mision m = new Mision();
        m.setNombre(nombre);
        m.setTipo(tipo);
        m.setCantidadNecesaria(cantidad);
        m.setOrden(orden);
        m.setNombreInsignia(nombreInsignia);
        m.setDescripcionInsignia(descripcionInsignia);
        return m;
    }

    private void marcarCompletada(ProgresoMision progreso, LocalDateTime fechaCompletada) {
        Mision mision = progreso.getMision();
        progreso.setFechaInicio(fechaCompletada.minusDays(7));
        progreso.setProgresoActual(mision.getCantidadNecesaria());
        progreso.setCompletada(true);
        progreso.setFechaCompletada(fechaCompletada);
        progreso.setInsignia(mision.crearInsigna());
    }
}
