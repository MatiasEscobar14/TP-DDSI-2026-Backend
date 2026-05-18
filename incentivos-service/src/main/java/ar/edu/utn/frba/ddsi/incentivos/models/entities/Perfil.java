package ar.edu.utn.frba.ddsi.incentivos.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.RegistroDonanteDTO;
import ar.edu.utn.frba.ddsi.incentivos.models.enums.TipoPersona;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Perfil {
    private String alias;
    private TipoPersona tipo;
    private Integer puntuacion;
    private List<Mision> misiones;
    private List<Insignia> insignias;

    public Perfil(RegistroDonanteDTO donante) {
        this.alias = donante.getNombreORazonSocial();
        this.tipo = TipoPersona.valueOf(donante.getTipoPersona().toUpperCase());
        this.puntuacion = calcularPuntuacion(donante);
    }

    private Integer calcularPuntuacion(RegistroDonanteDTO donante) {
       
    }
}
