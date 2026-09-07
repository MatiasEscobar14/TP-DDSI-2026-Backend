package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class HistorialEstadoDonacion {
  @Enumerated(EnumType.STRING)
  private EstadoDonacion estadoAnterior;
  @Enumerated(EnumType.STRING)
  private EstadoDonacion estadoNuevo;
  @Column(name = "fecha_cambio", nullable = false)
  private LocalDateTime fechaCambio;
  @Column(name = "observacion", nullable = true)
  private String observacion;
  //TODO: ESTO SE DEBE REFACTORIZAR PARA QUE SEA EL USERID/USERNAME
  @Column(name = "usuario_responsable", nullable = true)
  private String usuarioResponsable;

}