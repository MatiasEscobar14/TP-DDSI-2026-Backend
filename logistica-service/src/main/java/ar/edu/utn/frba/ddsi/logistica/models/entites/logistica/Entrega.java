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
    private Integer estadosPublicados;
    private Donacion donacion;
    @lombok.Setter(lombok.AccessLevel.NONE)
    private EstadoEntrega estado = EstadoEntrega.PENDIENTE;
    private List<Foto> fotos = new ArrayList<>();
    private Camion camionResponsable;
    private String rutaId;
    private String planificacionId;
    private Integer ordenParada;
    private LocalDateTime fechaInicioTraslado;
    private LocalDateTime fechaEntrega;
    private List<HistorialEstadoEntrega> historialEstados = new ArrayList<>();

    public void validarAsignacionARuta(String rutaId, Camion camion, int ordenParada) {
        validarCambioEstado(EstadoEntrega.ASIGNADA);
        if (rutaId == null || rutaId.isBlank() || camion == null || ordenParada < 1) {
            throw new IllegalArgumentException("La asignación requiere ruta, camión y orden de parada positivo");
        }
    }

    public void asignarARuta(String rutaId, Camion camion, int ordenParada, String usuarioResponsable) {
        validarAsignacionARuta(rutaId, camion, ordenParada);
        this.rutaId = rutaId;
        this.camionResponsable = camion;
        this.ordenParada = ordenParada;
        this.estado = EstadoEntrega.ASIGNADA;
        actualizarEstadoDonacion(EstadoDonacion.LISTA_PARA_ENTREGAR);
        registrarCambioEstado(EstadoEntrega.PENDIENTE, EstadoEntrega.ASIGNADA, null, usuarioResponsable, camion);
    }

    public void validarInicioTraslado(Camion camion) {
        validarCambioEstado(EstadoEntrega.EN_TRASLADO);
        if (camion == null || camionResponsable == null || !mismoCamion(camion)) {
            throw new IllegalStateException("El traslado debe iniciarse con el camión asignado");
        }
        if (rutaId == null || rutaId.isBlank() || ordenParada == null || ordenParada < 1) {
            throw new IllegalStateException("La entrega no tiene una asignación de ruta válida");
        }
    }

    private boolean mismoCamion(Camion camion) {
        return camion == camionResponsable || (camionResponsable.getId() != null
                && camionResponsable.getId().equals(camion.getId()));
    }

    public void iniciarTraslado(Camion camion, String usuarioResponsable){
        validarInicioTraslado(camion);

        EstadoEntrega estadoAnterior = this.estado;
        this.estado = EstadoEntrega.EN_TRASLADO;
        this.camionResponsable = camion;
        this.fechaInicioTraslado = LocalDateTime.now();

        actualizarEstadoDonacion(EstadoDonacion.EN_TRASLADO);

        registrarCambioEstado(estadoAnterior,EstadoEntrega.EN_TRASLADO,null,usuarioResponsable,camion);
    }

    public void confirmarRecepcion(List<Foto> fotos, String usuarioResponsable){
        validarCambioEstado(EstadoEntrega.ENTREGADA);
        validarFotos(fotos);

        EstadoEntrega estadoAnterior = this.estado;
        this.estado = EstadoEntrega.ENTREGADA;
        actualizarEstadoDonacion(EstadoDonacion.ENTREGADA);
        this.fechaEntrega = LocalDateTime.now();
        this.fotos.addAll(fotos);

        registrarCambioEstado(estadoAnterior,EstadoEntrega.ENTREGADA,null,usuarioResponsable,camionResponsable);
    }

    public void marcarNoRecibida(String observacion, String usuarioResponsable){
        validarCambioEstado(EstadoEntrega.NO_RECIBIDA);

        EstadoEntrega estadoAnterior = this.estado;
        this.estado = EstadoEntrega.NO_RECIBIDA;
        actualizarEstadoDonacion(EstadoDonacion.ENTREGA_FALLIDA);

        registrarCambioEstado(estadoAnterior,EstadoEntrega.NO_RECIBIDA,observacion,usuarioResponsable,camionResponsable);
    }

    public void volverAPendiente(String observacion, String usuarioResponsable){
        validarCambioEstado(EstadoEntrega.PENDIENTE);

        EstadoEntrega estadoAnterior = this.estado;
        this.estado = EstadoEntrega.PENDIENTE;
        actualizarEstadoDonacion(EstadoDonacion.EN_DEPOSITO);

        registrarCambioEstado(estadoAnterior,EstadoEntrega.PENDIENTE,observacion,usuarioResponsable,camionResponsable);
        this.rutaId = null;
        this.planificacionId = null;
        this.ordenParada = null;
        this.camionResponsable = null;
        this.fechaInicioTraslado = null;
        this.fechaEntrega = null;
    }

    // Actualiza la copia local. La sincronización con Donaciones se publica desde los servicios.
    private void actualizarEstadoDonacion(EstadoDonacion estadoDonacion) {
        if (donacion != null) {
            donacion.setEstado(estadoDonacion);
        }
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
        if (donacion != null) {
            EstadoDonacion estadoDonacion = switch (nuevoEstado) {
                case ASIGNADA -> EstadoDonacion.LISTA_PARA_ENTREGAR;
                case EN_TRASLADO -> EstadoDonacion.EN_TRASLADO;
                case ENTREGADA -> EstadoDonacion.ENTREGADA;
                case NO_RECIBIDA -> EstadoDonacion.ENTREGA_FALLIDA;
                case PENDIENTE -> EstadoDonacion.EN_DEPOSITO;
            };
            donacion.validarCambioEstado(estadoDonacion);
        }
    }

    private void validarFotos(List<Foto> fotos){
        if (fotos == null || fotos.isEmpty()) {
            throw new IllegalArgumentException("Las fotos son obligatorias");
        }
    }

}
