package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HistorialEstadoDonacion {
  private Long id;
  private EstadoDonacion estadoAnterior;
  private EstadoDonacion estadoNuevo;
  private LocalDateTime fechaCambio;
  private String observacion;
  //TODO: ESTO SE DEBE REFACTORIZAR PARA QUE SEA EL USERID/USERNAME
  private String usuarioResponsable;
}