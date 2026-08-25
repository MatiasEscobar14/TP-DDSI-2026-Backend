package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter @Setter
public class RegistroDonacion {
    private long id;
    private String descripcion;
    private List<Donacion> donaciones = new ArrayList<>();
    private PersonaHumana donanteHumano;
    private PersonaJuridica donanteJuridico;
    private List<Bien> bienes = new ArrayList<>();
    private EntidadBeneficiaria entidadBeneficiaria;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaUltimaModificacion;

    public RegistroDonacion(String descripcion) {
        this.descripcion = descripcion;
    }
}
