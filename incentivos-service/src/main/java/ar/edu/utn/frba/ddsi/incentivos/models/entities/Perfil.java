package ar.edu.utn.frba.ddsi.incentivos.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.RegistroDonanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import ar.edu.utn.frba.ddsi.incentivos.models.enums.TipoPersona;
import java.util.ArrayList;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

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
        this.puntuacion = 0;
        this.misiones = new ArrayList<>();
        this.insignias = new ArrayList<>();
    }

    public void calcularPuntuacion(List<Donacion> donaciones) {
        this.puntuacion = misiones.stream()
                .mapToInt(m -> {
                    m.calcularPuntos(donaciones);
                    return m.getPuntosOtorgados();
                })
                .sum();
    }

    public void addMision(Mision mision){

        this.misiones.add(mision);
    }

    public void addInsignia(Insignia insignia){

        this.insignias.add(insignia);
    }
}
