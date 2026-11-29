package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaHumana;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface IPersonaHumanaRepository extends JpaRepository<PersonaHumana,Long> {

  Optional<PersonaHumana> findByNroDocumento(String nroDocumento);

  List<PersonaHumana> findByNroDocumentoIn(Collection<String> nroDocumentos);

  List<PersonaHumana> findByUsuarioId(Long usuarioId);

  boolean existsByUsuarioId(Long usuarioId);

  boolean existsByIdAndUsuarioId(Long id, Long usuarioId);
}
