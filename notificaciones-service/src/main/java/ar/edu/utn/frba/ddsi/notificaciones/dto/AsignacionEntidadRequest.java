package ar.edu.utn.frba.ddsi.notificaciones.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class AsignacionEntidadRequest {
    private EntidadRequest entidad;
    private DonacionRequest donacion;
}
