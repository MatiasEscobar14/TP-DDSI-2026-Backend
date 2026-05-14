package ar.edu.utn.frba.ddsi.incentivos.models.entities;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaJuridica;
import ar.edu.utn.frba.ddsi.incentivos.models.enums.TipoPersona;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class Perfil {
    private String alias;
    private TipoPersona tipo;
    private Integer puntuacion;


    public Perfil(PersonaHumana persona) {
        alias = persona.getNombre()+" "+persona.getApellido();
        tipo = TipoPersona.HUMANA;
        puntuacion = 0;
}

    public Perfil(PersonaJuridica persona){
        alias = persona.getRazonSocial();
        tipo = TipoPersona.JURIDICA;
        puntuacion = 0;

    }
                    }
