package ar.edu.utn.frba.ddsi.incentivos.models.entities.estadoCategoria;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;

import java.time.LocalDateTime;

public class Transformador extends EstadoCategoria {

    @Override
    public void actualizarEstado(Donante donante) {
        this.setFechaDeNivelMaximo(LocalDateTime.now());
    }
}
