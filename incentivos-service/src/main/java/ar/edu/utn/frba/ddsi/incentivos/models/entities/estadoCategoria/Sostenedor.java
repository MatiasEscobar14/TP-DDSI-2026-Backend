package ar.edu.utn.frba.ddsi.incentivos.models.entities.estadoCategoria;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.HabilDonador;

import java.util.List;

public class Sostenedor extends EstadoCategoria {

    //Constructor para test
    public Sostenedor() {
        super("Sostenedor");
        setMisionesNecesarias(List.of(
                new HabilDonador(3)
        ));
    }

    @Override
    public void actualizarEstado(Donante donante) {
        donante.setEstadoCategoria(new Transformador());
    }
}
