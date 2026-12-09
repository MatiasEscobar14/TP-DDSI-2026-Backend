package ar.edu.utn.frba.ddsi.logistica.events;

import ar.edu.utn.frba.ddsi.logistica.events.dto.CambioEstadoDonacionEvent;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import java.util.UUID;
import java.nio.charset.StandardCharsets;

public final class EstadoEntregaEventMapper {
    private EstadoEntregaEventMapper() {}
    public static CambioEstadoDonacionEvent desde(Entrega entrega, int indice) {
        var h = entrega.getHistorialEstados().get(indice);
        String estado = switch (h.getEstadoNuevo()) {
            case ASIGNADA -> "LISTA_PARA_ENTREGAR";
            case EN_TRASLADO -> "EN_TRASLADO";
            case ENTREGADA -> "ENTREGADA";
            case NO_RECIBIDA -> "ENTREGA_FALLIDA";
            case PENDIENTE -> "EN_DEPOSITO";
        };
        var donacion = entrega.getDonacion();
        return new CambioEstadoDonacionEvent(
                UUID.nameUUIDFromBytes(("estado-entrega:" + entrega.getId() + ":" + indice).getBytes(StandardCharsets.UTF_8)),
                donacion.getRegistroDonacionId(), donacion.getIdDonacion(), estado,
                donacion.getEntidadDestino() == null ? null : donacion.getEntidadDestino().getIdEntidad(),
                "ENTREGADA".equals(estado) ? h.getFechaCambio() : null, (long) indice + 1, "LOGISTICA", h.getFechaCambio());
    }
}
