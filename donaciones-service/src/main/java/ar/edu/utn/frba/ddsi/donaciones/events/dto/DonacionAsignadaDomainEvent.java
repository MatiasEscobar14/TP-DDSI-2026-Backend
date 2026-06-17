package ar.edu.utn.frba.ddsi.donaciones.events.dto;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import lombok.Getter;

@Getter
public class DonacionAsignadaDomainEvent {
    private final Donacion donacion;
    private final EntidadBeneficiaria entidadAsignada;

    public DonacionAsignadaDomainEvent(Donacion donacion, EntidadBeneficiaria entidadAsignada) {
        this.donacion = donacion;
        this.entidadAsignada = entidadAsignada;
    }
}
