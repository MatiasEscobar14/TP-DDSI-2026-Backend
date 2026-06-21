package ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones;

import lombok.Data;

import java.util.List;

@Data
public class EntidadBeneficiaria {

    private String razonSocial;
    private Ubicacion ubicacion;
    private List<Contacto> contacto;
}
