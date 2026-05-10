package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import lombok.Getter;

import java.util.List;

@Getter
public class Representante {
    private PersonaHumana personaHumana;
    private List<PersonaJuridica> personaJuridicas;
}
