package ar.edu.utn.frba.ddsi.incentivos.models.entities;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.estadoCategoria.EstadoCategoria;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Getter
public class Donante {
    private long id;
    @Setter
    private EstadoCategoria estadoCategoria;
    private List<Insignia> insignias = new ArrayList<>();
    private List<Donacion> donaciones = new ArrayList<>();
    private List<Mision> misionesCompletadas = new ArrayList<>();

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

    public void agregarMisionCompletada(Mision mision) {
        this.misionesCompletadas.add(mision);
    }
}
