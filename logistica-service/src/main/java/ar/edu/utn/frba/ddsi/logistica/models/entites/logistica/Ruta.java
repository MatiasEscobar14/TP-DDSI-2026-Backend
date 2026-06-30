package ar.edu.utn.frba.ddsi.logistica.models.entites.logistica;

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
        validarInicioRuta();

        this.enCurso = true;

        entregas.forEach(entrega -> entrega.iniciarTraslado(camionAsignado, usuarioResponsable));
    }

    private void validarInicioRuta() {
        if(Boolean.TRUE.equals(enCurso)){
            throw new IllegalStateException("La ruta ya fue iniciada");
        }

        if(entregas == null || entregas.isEmpty()){
            throw new IllegalStateException("La ruta no posee entregas");
        }
    }
}
