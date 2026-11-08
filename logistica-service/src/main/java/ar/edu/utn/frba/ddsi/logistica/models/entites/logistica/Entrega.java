package ar.edu.utn.frba.ddsi.logistica.models.entites.logistica;

import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.validators.EstadoEntregaValidator;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Document(collection = "entregas")
public class Entrega {
    @Id
    private String id;
    private Long idDonacion;
    private Donacion donacion;
    private EstadoEntrega estado = EstadoEntrega.PENDIENTE;
    private List<Foto> fotos = new ArrayList<>();
    private Camion camionResponsable;
    private LocalDateTime fechaInicioTraslado;
    private LocalDateTime fechaEntrega;
    private List<HistorialEstadoEntrega> historialEstados = new ArrayList<>();

    public void iniciarTraslado(Camion camion, String usuarioResponsable){
        validarCambioEstado(EstadoEntrega.EN_TRASLADO);

        EstadoEntrega estadoAnterior = this.estado;
        this.estado = EstadoEntrega.EN_TRASLADO;
        this.camionResponsable = camion;
        this.fechaInicioTraslado = LocalDateTime.now();

        if (this.donacion != null) {
            this.donacion.setEstado(EstadoDonacion.EN_TRASLADO);
        }

        registrarCambioEstado(estadoAnterior,EstadoEntrega.EN_TRASLADO,null,usuarioResponsable,camion);
    }

    public void confirmarRecepcion(List<Foto> fotos, String usuarioResponsable){
        validarCambioEstado(EstadoEntrega.ENTREGADA);
        validarFotos(fotos);

        EstadoEntrega estadoAnterior = this.estado;
        this.estado = EstadoEntrega.ENTREGADA;
        this.fechaEntrega = LocalDateTime.now();
        this.fotos.addAll(fotos);

        registrarCambioEstado(estadoAnterior,EstadoEntrega.ENTREGADA,null,usuarioResponsable,camionResponsable);
    }

    public void marcarNoRecibida(String observacion, String usuarioResponsable){
        validarCambioEstado(EstadoEntrega.NO_RECIBIDA);

        EstadoEntrega estadoAnterior = this.estado;
        this.estado = EstadoEntrega.NO_RECIBIDA;

        registrarCambioEstado(estadoAnterior,EstadoEntrega.NO_RECIBIDA,observacion,usuarioResponsable,camionResponsable);
    }

    public void volverAPendiente(String observacion, String usuarioResponsable){
        validarCambioEstado(EstadoEntrega.PENDIENTE);

        EstadoEntrega estadoAnterior = this.estado;
        this.estado = EstadoEntrega.PENDIENTE;

        registrarCambioEstado(estadoAnterior,EstadoEntrega.PENDIENTE,observacion,usuarioResponsable,camionResponsable);
    }

    private void registrarCambioEstado(EstadoEntrega estadoAnterior,EstadoEntrega estadoNuevo,String observacion,String usuarioResponsable,Camion camion){
        HistorialEstadoEntrega historial = new HistorialEstadoEntrega();

        historial.setEstadoAnterior(estadoAnterior);
        historial.setEstadoNuevo(estadoNuevo);
        historial.setFechaCambio(LocalDateTime.now());
        historial.setObservacion(observacion);
        historial.setUsuarioResponsable(usuarioResponsable);
        historial.setCamionResponsable(camion);

        historialEstados.add(historial);
    }

    private void validarCambioEstado(EstadoEntrega nuevoEstado) {
        if (!EstadoEntregaValidator.esTransicionValida(this.estado, nuevoEstado)) {
            throw new IllegalStateException("No es posible pasar de " + this.estado + " a " + nuevoEstado);
        }
    }

    private void validarFotos(List<Foto> fotos){
        if (fotos == null || fotos.isEmpty()) {
            throw new IllegalArgumentException("Las fotos son obligatorias");
        }
    }

}
