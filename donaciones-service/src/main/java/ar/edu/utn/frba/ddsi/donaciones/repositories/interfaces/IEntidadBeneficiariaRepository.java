package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import java.util.List;
import java.util.Optional;

public interface IEntidadBeneficiariaRepository {
    EntidadBeneficiaria save(EntidadBeneficiaria entidad);
    Optional<EntidadBeneficiaria> findById(Long id);
    List<EntidadBeneficiaria> findAll();
    void delete(EntidadBeneficiaria entidad);
    boolean existsById(Long id);
}
