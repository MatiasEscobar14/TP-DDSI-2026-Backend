package ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones;

import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Bien;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoEntrega;
import lombok.Data;

import java.util.List;
@Data
public class Donacion {
    private Long idDonacion;
    private List<Bien> bienes;
    private EntidadBeneficiaria entidadDestino;
    private EstadoEntrega estado;
    private Donante donante;
}

