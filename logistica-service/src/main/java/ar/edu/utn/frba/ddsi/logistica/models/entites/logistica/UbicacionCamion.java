package ar.edu.utn.frba.ddsi.logistica.models.entites.logistica;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UbicacionCamion {

    private String direccion;
    private Double latitud;
    private Double longitud;
    private LocalDateTime fechaHora;
}
