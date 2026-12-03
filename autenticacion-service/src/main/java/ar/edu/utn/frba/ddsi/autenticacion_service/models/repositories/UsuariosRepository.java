package ar.edu.utn.frba.ddsi.autenticacion_service.models.repositories;

import ar.edu.utn.frba.ddsi.autenticacion_service.models.entities.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface UsuariosRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByNombreDeUsuario(String nombreDeUsuario);

    boolean existsByNombreDeUsuario(String nombreDeUsuario);

    @Query("SELECT u.nombreDeUsuario FROM Usuario u WHERE u.nombreDeUsuario IN :nombres")
    List<String> findNombresDeUsuarioExistentes(@Param("nombres") Collection<String> nombres);
}
