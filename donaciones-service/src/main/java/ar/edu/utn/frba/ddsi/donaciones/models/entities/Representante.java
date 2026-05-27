package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Representante {
    private String nombre;
    private String apellido;
    private String cargo;
    private String telefono;
    //TODO: DEFINIR SI UN REPRESENTANTE PUEDE ESTAR EN MAS DE UNA ENTIDAD
    //private List<PersonaJuridica> personaJuridicas;
}
