package ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones;

import ar.edu.utn.frba.ddsi.logistica.events.dto.DonacionRegistradaEvent;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Bien;

import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoDonacion;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data @AllArgsConstructor @NoArgsConstructor
public class Donacion {
    private Long idDonacion;
    private List<Bien> bienes;
    private EntidadBeneficiaria entidadDestino;
    private EstadoDonacion estado;
    private Donante donante;

}

