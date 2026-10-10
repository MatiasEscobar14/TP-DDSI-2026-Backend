package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IEntidadBeneficiariaRepository extends JpaRepository<EntidadBeneficiaria,Long> {

  boolean existsByRazonSocial(String razonSocial);
}
