package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
public class EntidadBeneficiaria {
    private String razonSocial;
    private Ubicacion ubicacion;
    //private contactosRepresentantes : List<Contacto>
    private List<Necesidad> necesidadesPendientes;
    private List<Necesidad> necesidadesCompletadas;
}
