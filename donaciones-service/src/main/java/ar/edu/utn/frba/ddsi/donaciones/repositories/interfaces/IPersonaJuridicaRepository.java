package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaJuridica;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface IPersonaJuridicaRepository extends JpaRepository<PersonaJuridica,Long> {

  Optional<PersonaJuridica> findByNroDocumento(String nroDocumento);

  List<PersonaJuridica> findByNroDocumentoIn(Collection<String> nroDocumentos);

  List<PersonaJuridica> findByUsuarioId(Long usuarioId);

  boolean existsByUsuarioId(Long usuarioId);

  boolean existsByIdAndUsuarioId(Long id, Long usuarioId);
}
