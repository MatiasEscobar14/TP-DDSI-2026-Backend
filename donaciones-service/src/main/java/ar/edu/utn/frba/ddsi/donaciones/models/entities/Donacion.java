package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import java.util.List;

public class Donacion {
    private List<Bien> bienes;
    private SubCategoria subCategoria;
    private String descripcion;
    private PersonaHumana donanteHumano;
    private PersonaJuridica donanteJuridico;
    private Representante representante;
}
