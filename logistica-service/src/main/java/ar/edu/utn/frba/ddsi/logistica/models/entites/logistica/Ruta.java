package ar.edu.utn.frba.ddsi.logistica.models.entites.logistica;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;
@Data
@Document(collection = "ruta_entrega")
public class Ruta {
    @Id
    private Long idRuta;
    private Camion camionAsignado;
    private List<Entrega> entregas;
    private LocalDateTime fechaPlanificacion;
    private Boolean enCurso;


    public Ruta(Camion camionAsignado) {
        this.camionAsignado = camionAsignado;
        this.fechaPlanificacion = LocalDateTime.now();
        this.enCurso = false;
    }


    public void iniciarRuta(String usuarioResponsable) {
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
