package ar.edu.utn.frba.ddsi.logistica.events.dto;

import ar.edu.utn.frba.ddsi.logistica.events.dto.CamionDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ComprobanteEntregaDTO {
    private LocalDateTime fechaHora;
    private CamionDTO camionResponsable;
}
