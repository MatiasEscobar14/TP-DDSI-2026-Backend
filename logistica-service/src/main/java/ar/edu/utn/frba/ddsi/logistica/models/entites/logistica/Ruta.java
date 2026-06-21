package ar.edu.utn.frba.ddsi.logistica.models.entites.logistica;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
@Data
public class Ruta {
    private Long idRuta;
    private Camion camionAsignado;
    private List<Entrega> entregas;
    private Boolean enCurso;
    private LocalDateTime fechaDePlanificacion;

    public void inicarRuta(){
        this.enCurso = true;
    }
}
