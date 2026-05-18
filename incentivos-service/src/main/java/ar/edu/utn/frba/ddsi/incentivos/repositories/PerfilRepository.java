package ar.edu.utn.frba.ddsi.incentivos.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaHumana;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Perfil;

import java.util.ArrayList;
import java.util.List;

public class PerfilRepository {

    private final List<Perfil> perfiles = new ArrayList<>();

    public void agregarOrdenadoPuntos(Perfil perfil){
        perfiles.add(perfil);
        perfiles.sort((p1, p2) -> p2.getPuntuacion() - p1.getPuntuacion());
    }

    public void ordernarPor(String criterio){
        switch (criterio){
            case "nombre":
                perfiles.sort((p1, p2) -> p1.getAlias().compareTo(p2.getAlias()));
                break;
            case "puntuacion":
                perfiles.sort((p1, p2) -> p2.getPuntuacion() - p1.getPuntuacion());
                break;

    }
}}
