package ar.edu.utn.frba.ddsi.incentivos.models;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.progreso.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.progresoCategoria.*;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.*;
import ar.edu.utn.frba.ddsi.incentivos.mappers.BienMapperImpl;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.input.BienInputDTO;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class GamificacionTest {
    private Mision mision(long id, TipoMision tipo, int objetivo, int orden, String categoria) {
        return new Mision(id, tipo.name(), tipo, objetivo, orden, "Insignia", "Logro", categoria);
    }
    private RegistroDonacion registro(Donante d, int cantidad, Categoria categoria, LocalDate fecha) {
        Donacion donacion = new Donacion(1L, d, fecha.atStartOfDay());
        donacion.setSubcategoria(new Subcategoria(1L, "Sub", categoria));
        donacion.agregarBien(new BienMapperImpl().toDomain(new BienInputDTO(1L, "Bien", cantidad)));
        return new RegistroDonacion(1L, d, new ArrayList<>(List.of(donacion)));
    }
    @Test void cantidadesOrdenAscensosInsigniasYEventosSinReutilizarRegistro() {
        Mision habil = mision(1, TipoMision.HABIL_DONADOR, 10, 1, "Colaborador");
        Mision exito = mision(2, TipoMision.DONACIONES_EXITOSAS, 1, 2, "Colaborador");
        Mision sostenedor = mision(3, TipoMision.HABIL_DONADOR, 20, 1, "Sostenedor");
        Mision transformador = mision(4, TipoMision.HABIL_DONADOR, 30, 1, "Transformador");
        var catalogo = List.of(exito, transformador, sostenedor, habil);
        Donante d = new Donante(1L, new Colaborador());
        d.inicializarMisiones(catalogo);
        assertSame(habil, d.obtenerProgresoMisionActual().getMision());
        d.procesarRegistroDonacion(null);
        d.procesarRegistroDonacion(registro(d, 10, new Categoria(1, "Ropa"), LocalDate.now()));
        assertEquals(1, d.obtenerProgresoMisionActual().getProgresoRestante());
        d.procesarRegistroDonacion(registro(d, 11, new Categoria(1, "Ropa"), LocalDate.now()));
        assertSame(exito, d.obtenerProgresoMisionActual().getMision());
        assertEquals(0, d.obtenerProgresoMisionActual().getProgresoActual());
        Donacion entrega = new Donacion();
        entrega.setEntregadaExitosamente(false);
        d.procesarDonacionEntregada(entrega);
        assertFalse(d.obtenerProgresoMisionActual().isCompletada());
        entrega.setEntregadaExitosamente(true);
        d.procesarDonacionEntregada(entrega);
        d.inicializarMisiones(catalogo);
        assertInstanceOf(Sostenedor.class, d.getProgresoCategoria());
        assertSame(sostenedor, d.obtenerProgresoMisionActual().getMision());
        d.procesarRegistroDonacion(registro(d, 21, new Categoria(1, "Ropa"), LocalDate.now()));
        d.inicializarMisiones(catalogo);
        assertInstanceOf(Transformador.class, d.getProgresoCategoria());
        d.procesarRegistroDonacion(registro(d, 31, new Categoria(1, "Ropa"), LocalDate.now()));
        assertNull(d.obtenerProgresoMisionActual());
        assertNotNull(d.getProgresoCategoria().getFechaDeNivelMaximo());
        assertEquals(4, d.getProgresosMisiones().stream().filter(p -> p.getInsignia() != null).count());
        d.getProgresosMisiones().forEach(ProgresoMision::completar);
        var eventos = d.obtenerYLimpiarEventos();
        assertEquals(4, eventos.stream().filter(CumplimientoMisionDomainEvent.class::isInstance).count());
        assertEquals(2, eventos.stream().filter(CambioCategoriaDomainEvent.class::isInstance).count());
    }
    @Test void completitudCuentaIdentidadesDistintasYToleraNulos() {
        Donante d = new Donante(1L, new Colaborador());
        d.inicializarMisiones(List.of(mision(1, TipoMision.COMPLETITUD, 2, 1, "Colaborador")));
        var p = d.obtenerProgresoMisionActual();
        d.procesarRegistroDonacion(new RegistroDonacion(1L, d, Arrays.asList(null, new Donacion())));
        d.procesarRegistroDonacion(registro(d, 1, new Categoria(1, "Ropa"), LocalDate.now()));
        d.procesarRegistroDonacion(registro(d, 1, new Categoria(1, "Ropa duplicada"), LocalDate.now()));
        assertEquals(1, p.getProgresoActual());
        d.procesarRegistroDonacion(registro(d, 1, new Categoria(2, "Alimentos"), LocalDate.now()));
        assertTrue(p.isCompletada());
    }
    @Test void rachaExpiraSinDonacionesPeroConservaLogrosCompletados() {
        Donante d = new Donante(1L, new Colaborador());
        d.inicializarMisiones(List.of(mision(1, TipoMision.RACHA, 3, 1, "Colaborador")));
        ProgresoRacha p = (ProgresoRacha) d.obtenerProgresoMisionActual();
        LocalDate mesAnterior = LocalDate.now().minusMonths(1).withDayOfMonth(1);
        d.procesarRegistroDonacion(registro(d, 1, new Categoria(1, "Ropa"), mesAnterior));
        d.procesarRegistroDonacion(registro(d, 1, new Categoria(1, "Ropa"), mesAnterior));
        assertEquals(1, p.getProgresoActual());
        d.actualizarVigencia(mesAnterior.plusMonths(1).withDayOfMonth(28));
        assertEquals(1, p.getProgresoActual());
        d.actualizarVigencia(mesAnterior.plusMonths(2));
        assertEquals(0, p.getProgresoActual());
        // Frontera diciembre/enero y evento atrasado.
        p.setUltimoMes(12); p.setUltimoAnio(2025); p.setRachaActual(2); p.setProgresoActual(2);
        p.actualizarVigencia(LocalDate.of(2026, 1, 31));
        assertEquals(2, p.getProgresoActual());
        p.actualizarVigencia(LocalDate.of(2026, 2, 1));
        assertEquals(0, p.getProgresoActual());
        p.setCompletada(true); p.setProgresoActual(3);
        p.actualizarVigencia(LocalDate.of(2027, 1, 1));
        assertEquals(3, p.getProgresoActual());
    }
}
