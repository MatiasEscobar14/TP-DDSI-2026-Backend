package ar.edu.utn.frba.ddsi.incentivos.models.analitica;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class PosicionRanking {
    @Column(name = "posicion", nullable = false)
    private int posicion;
    @Column(name = "donante_id", nullable = false)
    private Long donanteId;
    @Column(name = "nombre_donante")
    private String nombre;
    @Column(name = "misiones_completadas", nullable = false)
    private long misionesCompletadas;

    public PosicionRanking(int posicion, ActividadMensualDonante actividad) {
        this.posicion = posicion;
        this.donanteId = actividad.donanteId();
        this.nombre = actividad.nombre();
        this.misionesCompletadas = actividad.misionesCompletadas();
    }
}
