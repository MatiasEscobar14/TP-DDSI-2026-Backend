package ar.edu.utn.frba.ddsi.incentivos.models.entities.estadoCategoria;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;

public class Colaborador extends EstadoCategoria {

    @Override
    public void actualizarEstado(Donante donante) {
        donante.setEstadoCategoria(new Sostenedor());
    }
}
