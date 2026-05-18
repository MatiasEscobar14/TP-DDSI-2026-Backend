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
        this.alias = persona.getNombre()+" "+persona.getApellido();
        this.tipo = TipoPersona.HUMANA;
        this.puntuacion = calcularPuntuacion(persona);
}

    public Perfil(PersonaJuridica persona){
        this.alias = persona.getRazonSocial();
        this.tipo = TipoPersona.JURIDICA;
        this.puntuacion = calcularPuntuacion(persona);

    }

    private Integer calcularPuntuacion(PersonaHumana persona) {
            donaciones=donacionesRepository.getDonaciones(persona);

                    }}
