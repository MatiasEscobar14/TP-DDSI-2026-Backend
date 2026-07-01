package ar.edu.utn.frba.ddsi.logistica.repositories.interfaces;

import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.EntidadBeneficiaria;

import java.util.Optional;

public interface IEntidadesBeneficiariasRepository {
    Optional<EntidadBeneficiaria> getEntidadById(long id);
}
