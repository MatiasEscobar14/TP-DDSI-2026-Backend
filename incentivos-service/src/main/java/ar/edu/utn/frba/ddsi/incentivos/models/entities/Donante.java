package ar.edu.utn.frba.ddsi.incentivos.models.entities;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.estadoCategoria.EstadoCategoria;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.CumplimientoMisionDomainEvent;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter @Setter
@NoArgsConstructor
@Entity @Table(name = "donantes")
public class Donante {
    @Id
    private Long id;
    @Column(name = "nombre")
    private String nombre;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estado_categoria_id", referencedColumnName = "id", nullable = false)
    private EstadoCategoria estadoCategoria;
    @OneToMany
    @JoinColumn(name = "donante_id", nullable = false)
    private List<Insignia> insignias = new ArrayList<>();
    @OneToMany(mappedBy = "donante")
    private List<Donacion> donaciones = new ArrayList<>();
    @OneToMany
    @JoinColumn(name = "donante_id", nullable = false)
    private List<Mision> misionesCompletadas = new ArrayList<>();
    @OneToMany
    @JoinColumn(name = "donante_id", nullable = false)
    private List<Contacto> contactos = new ArrayList<>();

    private final List<Object> eventosDeDominio = new ArrayList<>();

    public Donante(Long id, EstadoCategoria estadoCategoria) {
        this.id = id;
        this.estadoCategoria = estadoCategoria;
    }

    public void otorgarInsignia(Insignia insignia) {
        this.insignias.add(insignia);
    }

    public void agregarDonacion(Donacion donacion) {
        this.donaciones.add(donacion);
    }

    public void registrarEvento(Object evento) {
        this.eventosDeDominio.add(evento);
    }

    public void agregarMisionCompletada(Mision mision) {
        this.misionesCompletadas.add(mision);
        this.registrarEvento(new CumplimientoMisionDomainEvent(this, mision.getNombre()));
    }

    public List<Object> obtenerYLimpiarEventos() {
        List<Object> eventos = new ArrayList<>(this.eventosDeDominio);
        this.eventosDeDominio.clear();
        return eventos;
    }
}
