package ar.edu.utn.frba.ddsi.logistica.models.entites.logistica;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
@Data
@Document(collection = "rutas")
public class Ruta {
    @Id
    private String id;
    private Camion camionAsignado;
    private List<Entrega> entregas = new ArrayList<>();
    private LocalDateTime fechaPlanificacion;
    private Boolean enCurso;

    private List<String> entregaIds = new ArrayList<>();

    public Ruta(Camion camionAsignado) {
        this.camionAsignado = camionAsignado;
        this.fechaPlanificacion = LocalDateTime.now();
        this.enCurso = false;
    }

    public void iniciarRuta(String usuarioResponsable) {
        validarInicioRuta();

        this.enCurso = true;
        if (this.camionAsignado != null) {
            this.camionAsignado.setConductor(usuarioResponsable);
        }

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