package ar.edu.utn.frba.ddsi.autenticacion_service.dto;

import ar.edu.utn.frba.ddsi.autenticacion_service.models.entities.Rol;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponseDTO {
    private String accessToken;
    private String refreshToken;
    @Builder.Default
    private String tipoToken = "Bearer";
    private Long usuarioId;
    private String nombreDeUsuario;
    private Rol rol;
}
