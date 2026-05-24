package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import lombok.Getter;

import java.util.List;

@Getter
public class Donacion {
    private List<Bien> bienes;
    private SubCategoria subCategoria;
    private String descripcion;
    private PersonaHumana donanteHumano;
    private PersonaJuridica donanteJuridico;
    private Representante representante;
}
