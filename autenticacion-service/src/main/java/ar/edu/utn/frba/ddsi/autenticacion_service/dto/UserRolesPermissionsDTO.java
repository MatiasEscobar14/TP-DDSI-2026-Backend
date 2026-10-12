package ar.edu.utn.frba.ddsi.autenticacion_service.dto;

import ar.edu.utn.frba.ddsi.autenticacion_service.models.entities.Permiso;
import ar.edu.utn.frba.ddsi.autenticacion_service.models.entities.Rol;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRolesPermissionsDTO {
    private String username;
    private Rol rol;
    private List<Permiso> permisos;
}
