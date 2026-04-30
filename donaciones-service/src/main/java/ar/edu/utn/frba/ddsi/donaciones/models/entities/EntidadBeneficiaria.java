package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
public class EntidadBeneficiaria {
    private String razonSocial;
    private Ubicacion ubicacion;
    private List<Contacto> contactosRepresentantes;
    private List<Necesidad> necesidades;

    public List<Necesidad> getNecesidadesCompletadas(){
        return necesidades.stream()
                .filter(Necesidad::getCompletada)
                .toList();
    }

    public List<Necesidad> getNecesidadesPendientes(){
        return necesidades.stream()
                .filter(necesidad -> !necesidad.getCompletada())
                .toList();
    }
}
