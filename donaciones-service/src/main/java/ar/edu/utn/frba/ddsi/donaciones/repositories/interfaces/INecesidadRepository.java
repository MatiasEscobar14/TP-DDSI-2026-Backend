package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Necesidad;
import org.springframework.data.jpa.repository.JpaRepository;

public interface INecesidadRepository extends JpaRepository<Necesidad,Long> {

  boolean existsByEntidadBeneficiariaIdAndDescripcion(Long entidadBeneficiariaId, String descripcion);

}
