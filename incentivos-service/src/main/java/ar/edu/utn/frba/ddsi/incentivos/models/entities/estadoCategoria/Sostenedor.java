package ar.edu.utn.frba.ddsi.incentivos.models.entities.estadoCategoria;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;

public class Sostenedor extends EstadoCategoria {

    @Override
    public void actualizarEstado(Donante donante) {
        donante.setEstadoCategoria(new Transformador());
    }
}
