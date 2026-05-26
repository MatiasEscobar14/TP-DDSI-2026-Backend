package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import lombok.Data;
import lombok.Getter;

import java.util.List;

@Data
public class Representante {
    private String nombre;
    private String apellido;
    private String cargo;
    private String telefono;
    //TODO: DEFINIR SI UN REPRESENTANTE PUEDE ESTAR EN MAS DE UNA ENTIDAD
    //private List<PersonaJuridica> personaJuridicas;
}
