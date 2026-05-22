package ar.edu.utn.frba.ddsi.incentivos.repositories.interfaces;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Perfil;

public interface IPerfilRepository {
    public void agregarOrdenadoPuntos(Perfil perfil);
    public void ordernarPor(String criterio);
}
