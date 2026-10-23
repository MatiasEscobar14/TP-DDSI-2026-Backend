package ar.edu.utn.frba.ddsi.notificaciones.events.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class BienvenidaDonanteEvent {
    private DonanteEvent donante;
    private String nombreDeUsuario;
    private String contraseniaPorDefecto;
}
