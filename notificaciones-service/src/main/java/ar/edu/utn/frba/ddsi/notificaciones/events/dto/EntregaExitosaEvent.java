package ar.edu.utn.frba.ddsi.notificaciones.events.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class EntregaExitosaEvent {
    private DonanteEvent donante;
    private EntidadEvent entidad;
    private ComprobanteEntregaDTO comprobante;
}
