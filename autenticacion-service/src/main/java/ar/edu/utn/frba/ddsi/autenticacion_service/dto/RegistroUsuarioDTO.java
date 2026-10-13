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
public class RegistroUsuarioDTO {
    private String nombreDeUsuario;
    private String contrasenia;
    private Rol rol;
}
