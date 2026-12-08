package ar.edu.utn.frba.ddsi.incentivos.models.entities;

import ar.edu.utn.frba.ddsi.incentivos.events.dto.CambioCategoriaDomainEvent;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.CumplimientoMisionDomainEvent;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.progreso.ProgresoMision;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.progresoCategoria.ProgresoCategoria;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.util.Comparator;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.progreso.ProgresoMisionFactory;

@Getter @Setter
@NoArgsConstructor
@Entity @Table(name = "donantes")
public class Donante {
    @Id
    private Long id;
    @Column(name = "nombre")
    private String nombre;
    @Column(name = "usuario_id", unique = true)
    private Long usuarioId;
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "progreso_categoria_id", nullable = false)
    private ProgresoCategoria progresoCategoria;
    @OneToMany(mappedBy = "donante")
    private List<Donacion> donaciones = new ArrayList<>();
    @OneToMany(mappedBy = "donante", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<ProgresoMision> progresosMisiones = new ArrayList<>();
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "donante_id", nullable = false)
    private List<Contacto> contactos = new ArrayList<>();
    @Transient
    private final List<Object> eventosDeDominio = new ArrayList<>();

    public Donante(Long id, ProgresoCategoria progresoCategoria) {
        this.id = id;
        this.progresoCategoria = progresoCategoria;
    }

    public void agregarDonacion(Donacion donacion) {
        this.donaciones.add(donacion);
    }

    public void registrarEvento(Object evento) {
        this.eventosDeDominio.add(evento);
    }

    public void registrarMisionCompletada(ProgresoMision progreso) {
        registrarEvento(new CumplimientoMisionDomainEvent(this, progreso.getMision().getNombre(), progreso.getInsignia()));
        if (progresoCategoria.actualizarEstado(this)) {
            registrarEvento(new CambioCategoriaDomainEvent(this, progresoCategoria.getNombreCategoria()));
        }
    }

    public List<Object> obtenerYLimpiarEventos() {
        List<Object> eventos = new ArrayList<>(this.eventosDeDominio);
        this.eventosDeDominio.clear();
        return eventos;
    }

    public void inicializarMisiones(List<Mision> catalogo) {
        progresoCategoria.configurarMisiones(catalogo);
        var factory = new ProgresoMisionFactory();
        for (var mision : progresoCategoria.getMisionesNecesarias()) {
            boolean existe = progresosMisiones.stream().anyMatch(p -> p.getMision() == mision
                    || (mision.getId() != null && mision.getId().equals(p.getMision().getId())));
            if (!existe) progresosMisiones.add(factory.crear(this, mision));
        }
    }

    public void actualizarVigencia(LocalDate hoy) {
        progresosMisiones.forEach(p -> p.actualizarVigencia(hoy));
    }

    public void procesarRegistroDonacion(RegistroDonacion registroDonacion) {
        ProgresoMision progresoMision = obtenerProgresoMisionActual();

        if (progresoMision == null) {
            return;
        }

        progresoMision.procesarDonacion(registroDonacion, null);
    }

    public void procesarDonacionEntregada(Donacion donacion) {
        ProgresoMision progresoMision = obtenerProgresoMisionActual();

        if (progresoMision == null) {
            return;
        }

        progresoMision.procesarDonacion(null, donacion);
    }

    public ProgresoMision obtenerProgresoMisionActual() {
        return progresosMisiones.stream()
                .filter(progreso -> !progreso.isCompletada())
                .filter(progreso -> progresoCategoria.incluye(progreso.getMision()))
                .min(Comparator.comparingInt(p -> p.getMision().getOrden()))
                .orElse(null);
    }
}
