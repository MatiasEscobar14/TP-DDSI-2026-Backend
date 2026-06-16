package ar.edu.utn.frba.ddsi.incentivos.models.entities;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.estadoCategoria.EstadoCategoria;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import ar.edu.utn.frba.ddsi.incentivos.events.CumplimientoMisionEvent;
import lombok.Getter;
import lombok.Setter;
import lombok.AccessLevel;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Donante {
    private long id;
    private String nombre;
    private EstadoCategoria estadoCategoria;
    private List<Insignia> insignias = new ArrayList<>();
    private List<Donacion> donaciones = new ArrayList<>();
    private List<Mision> misionesCompletadas = new ArrayList<>();
    private List<Contacto> contactos = new ArrayList<>();

    private final List<Object> eventosDeDominio = new ArrayList<>();

    public Donante(long id, EstadoCategoria estadoCategoria) {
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
        this.registrarEvento(new CumplimientoMisionEvent(this, mision.getNombre()));
    }

    public List<Object> obtenerYLimpiarEventos() {
        List<Object> eventos = new ArrayList<>(this.eventosDeDominio);
        this.eventosDeDominio.clear();
        return eventos;
    }
}
