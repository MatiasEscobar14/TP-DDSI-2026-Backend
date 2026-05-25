package ar.edu.utn.frba.ddsi.incentivos.models.entities.mision;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Insignia;

public interface Mision {
    void procesarDonacion(Donacion donacion);
    Boolean misionCompletada();
    Boolean getCompletada();
    Integer distanciaAlObjetivo();
    Insignia otorgarInsignia();
}
