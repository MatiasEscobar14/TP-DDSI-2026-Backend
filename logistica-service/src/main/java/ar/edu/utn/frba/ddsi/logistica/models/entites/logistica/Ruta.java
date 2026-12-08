package ar.edu.utn.frba.ddsi.logistica.models.entites.logistica;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoEntrega;
@Data
@Document(collection = "rutas")
public class Ruta {
    @Id
    private String id;
    private String planificacionId;
    private ar.edu.utn.frba.ddsi.logistica.events.dto.InicioRutaEvent notificacionInicio;
    private List<String> publicacionesConfirmadas = new ArrayList<>();
    private Camion camionAsignado;
    private List<Entrega> entregas = new ArrayList<>();
    private LocalDateTime fechaPlanificacion;
    private Boolean enCurso;
    private LocalDateTime fechaInicio;
    private String conductorResponsable;

    private List<String> entregaIds = new ArrayList<>();

    public Ruta(Camion camionAsignado) {
        this.camionAsignado = camionAsignado;
        this.fechaPlanificacion = LocalDateTime.now();
        this.enCurso = false;
    }

    public void asignarEntregas(List<Entrega> entregasOrdenadas, String usuarioResponsable) {
        if (id == null || id.isBlank() || camionAsignado == null) {
            throw new IllegalStateException("La ruta debe tener identificador y camión antes de asignar entregas");
        }
        if (Boolean.TRUE.equals(enCurso) || !entregas.isEmpty()) {
            throw new IllegalStateException("La ruta ya tiene entregas o está en curso");
        }
        if (entregasOrdenadas == null || entregasOrdenadas.isEmpty()) {
            throw new IllegalArgumentException("La ruta debe tener entregas");
        }
        var ids = new HashSet<String>();
        for (Entrega entrega : entregasOrdenadas) {
            if (entrega == null || entrega.getId() == null || entrega.getId().isBlank()
                    || !ids.add(entrega.getId()) || entrega.getEstado() != EstadoEntrega.PENDIENTE
                    || entrega.getRutaId() != null) {
                throw new IllegalStateException("Las entregas deben estar identificadas, pendientes y sin ruta, sin duplicados");
            }
        }
        for (int i = 0; i < entregasOrdenadas.size(); i++) {
            entregasOrdenadas.get(i).validarAsignacionARuta(id, camionAsignado, i + 1);
        }
        this.entregas = new ArrayList<>(entregasOrdenadas);
        for (int i = 0; i < entregas.size(); i++) {
            entregas.get(i).asignarARuta(id, camionAsignado, i + 1, usuarioResponsable);
        }
        this.entregaIds = entregas.stream().map(Entrega::getId).toList();
    }

    public void iniciarRuta(String usuarioResponsable) {
        validarInicioRuta();

        this.fechaInicio = LocalDateTime.now();
        this.conductorResponsable = usuarioResponsable;
        this.enCurso = true;
        if (this.camionAsignado != null) {
            this.camionAsignado.setConductor(usuarioResponsable);
        }

        entregas.forEach(entrega -> entrega.iniciarTraslado(camionAsignado, usuarioResponsable));
        camionAsignado.iniciarRecorrido(id);
        this.enCurso = true;
    }

    public String getEstado() {
        if (Boolean.TRUE.equals(enCurso) && entregas != null && !entregas.isEmpty()
                && entregas.stream().allMatch(e -> e.getEstado() == EstadoEntrega.ENTREGADA || e.getEstado() == EstadoEntrega.NO_RECIBIDA))
            return "FINALIZADA";
        return Boolean.TRUE.equals(enCurso) ? "EN_CURSO" : "PLANIFICADA";
    }

    public String getConductor() {
        return conductorResponsable != null ? conductorResponsable : camionAsignado == null ? null : camionAsignado.getConductor();
    }

    private void validarInicioRuta() {
        if (camionAsignado == null) {
            throw new IllegalStateException("La ruta no tiene camión asignado");
        }
        if(Boolean.TRUE.equals(enCurso)){
            throw new IllegalStateException("La ruta ya fue iniciada");
        }

        if(entregas == null || entregas.isEmpty()){
            throw new IllegalStateException("La ruta no posee entregas");
        }
        camionAsignado.validarInicioRecorrido(id);
        for (Entrega entrega : entregas) {
            if (entrega == null || id == null || !id.equals(entrega.getRutaId())) {
                throw new IllegalStateException("La entrega no pertenece a esta ruta");
            }
            entrega.validarInicioTraslado(camionAsignado);
        }
    }
}