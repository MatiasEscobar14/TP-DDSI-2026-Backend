package ar.edu.utn.frba.ddsi.autenticacion_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CambioContraseniaDTO {
    private String contraseniaActual;
    private String nuevaContrasenia;
}
