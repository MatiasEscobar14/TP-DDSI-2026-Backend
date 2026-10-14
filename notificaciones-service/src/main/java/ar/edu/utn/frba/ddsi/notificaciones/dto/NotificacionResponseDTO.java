package ar.edu.utn.frba.ddsi.notificaciones.dto;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.EstadoNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;

import java.time.LocalDate;
import java.util.List;

public record NotificacionResponseDTO(
        Long id,
        String tipoNotificacion,
        String titulo,
        String mensaje,
        LocalDate fecha,
        String destinatario
) {
    public static NotificacionResponseDTO de(Notificacion n) {
        List<EstadoNotificacion> historial = n.getHistorialEstados();
        LocalDate fecha = (historial == null || historial.isEmpty())
                ? null
                : historial.getFirst().getFechaHoraCambio().toLocalDate();

        return new NotificacionResponseDTO(
                n.getId(),
                n.getMedioNotificacion() != null ? n.getMedioNotificacion().name() : null,
                n.getAsunto(),
                n.getMensaje(),
                fecha,
                n.getDestinatario() != null ? n.getDestinatario().getNombre() : null
        );
    }
}
