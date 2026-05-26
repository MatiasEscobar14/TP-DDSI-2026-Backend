package ar.edu.utn.frba.ddsi.incentivos.dto;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Insignia;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Perfil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
public class NotificationInsigniaRequest {
    private Insignia insignia;
    private Perfil perfil;

}
