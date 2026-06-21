package ar.edu.utn.frba.ddsi.logistica.events.dto;

import ar.edu.utn.frba.ddsi.logistica.events.dto.ComprobanteEntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.events.dto.DonanteEvent;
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
