package ar.edu.utn.frba.ddsi.logistica.models.entites.logistica;

import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoEntrega;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class HistorialEstadoEntrega {
  private EstadoEntrega estadoAnterior;
  private EstadoEntrega estadoNuevo;
  private LocalDateTime fechaCambio;
  private String observacion;
  private String usuarioResponsable;
  private Camion camionResponsable;
}
