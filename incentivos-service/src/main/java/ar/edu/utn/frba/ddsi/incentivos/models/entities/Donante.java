package ar.edu.utn.frba.ddsi.incentivos.models.entities;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.estadoCategoria.EstadoCategoria;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Getter
public class Donante {
    private long id;
    @Setter
    private EstadoCategoria estadoCategoria;
    private List<Insignia> insignias;
    private List<Donacion> donaciones;

    public void otorgarInsignia(Insignia insignia) {
        this.insignias.add(insignia);
    }

    public void agregarDonacion(Donacion donacion) {
        this.donaciones.add(donacion);
    }
}
