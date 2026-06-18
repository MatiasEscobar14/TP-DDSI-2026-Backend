package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Ubicacion {
    private String pais;
    private String provincia;
    private String ciudad;
    private String codigoPostal;
    private String direccion;
    private String latitud;
    private String longitud;
}
