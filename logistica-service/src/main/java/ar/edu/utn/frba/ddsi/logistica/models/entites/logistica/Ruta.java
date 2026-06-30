package ar.edu.utn.frba.ddsi.logistica.models.entites.logistica;

import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
@Data
public class Ruta {

    private Long idRuta;
    private Camion camionAsignado;
    private List<Entrega> entregas;
    private LocalDateTime fechaDePlanificacion;
    private Boolean enCurso;

    public void inicarRuta(String usuarioResponsable) {
        this.enCurso = true;

        entregas.forEach(entrega ->entrega.iniciarTraslado(camionAsignado, usuarioResponsable));
    }
}
