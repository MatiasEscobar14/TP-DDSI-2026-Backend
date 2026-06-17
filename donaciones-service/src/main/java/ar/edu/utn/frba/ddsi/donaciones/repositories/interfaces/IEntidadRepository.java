package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import java.util.List;

public interface IEntidadRepository {
    List<EntidadBeneficiaria> obtenerTodas();
}
