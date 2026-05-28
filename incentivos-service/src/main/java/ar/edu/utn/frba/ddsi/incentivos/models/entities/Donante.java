package ar.edu.utn.frba.ddsi.incentivos.models.entities;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.estadoCategoria.EstadoCategoria;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.observers.IObserver;
import lombok.Getter;
import lombok.Setter;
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
    private List<IObserver> observers = new ArrayList<>();

    public Donante(long id, EstadoCategoria estadoCategoria) {
        this.id = id;
        this.estadoCategoria = estadoCategoria;
    }

    public void agregarObserver(IObserver observer) {
        this.observers.add(observer);
    }

    public void otorgarInsignia(Insignia insignia) {
        this.insignias.add(insignia);
    }

    public void agregarDonacion(Donacion donacion) {
        this.donaciones.add(donacion);
    }

    public void agregarMisionCompletada(Mision mision) {
        this.misionesCompletadas.add(mision);
        this.observers.forEach(o->o.serNotificadoPorCumplimientoMision(this, mision.getNombre()));
    }
}
