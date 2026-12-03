package ar.edu.utn.frba.ddsi.donaciones.events.dto;

import java.util.List;
import java.util.UUID;

/** Snapshot sin datos personales; se observa solo si la transaccion confirma. */
public record RecepcionDonacionConfirmada(
    Long registroDonacionId,
    List<Long> donacionIds,
    int cantidadBienes,
    int cantidadFotos,
    UUID eventId
) {
  public RecepcionDonacionConfirmada {
    donacionIds = donacionIds.stream().toList();
  }
}
