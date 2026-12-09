package ar.edu.utn.frba.ddsi.notificaciones.models.repositories;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.TipoEstadoNotificacion;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface INotificacionRepository extends JpaRepository<Notificacion, Long> {
    @Query("SELECT n FROM Notificacion n WHERE n.estadoActual = :estado AND n.claveEventoDestinatario IS NOT NULL")
    List<Notificacion> findInicioPendiente(@Param("estado") TipoEstadoNotificacion estado, Pageable pageable);
    boolean existsByClaveEventoDestinatario(String clave);
    List<Notificacion> findAll();

    Optional<Notificacion> findById(Long id);

    Notificacion save(Notificacion notificacion);

    void delete(Notificacion notificacion);

    @Query("SELECT n FROM Notificacion n WHERE n.destinatario.usuarioId = :usuarioId ORDER BY n.id DESC")
    List<Notificacion> findByUsuarioId(@Param("usuarioId") Long usuarioId);

    @Query("SELECT n FROM Notificacion n WHERE n.id = :id AND n.destinatario.usuarioId = :usuarioId")
    Optional<Notificacion> findByIdAndUsuarioId(@Param("id") Long id, @Param("usuarioId") Long usuarioId);

    @Query("SELECT n FROM Notificacion n WHERE n.estadoActual = :estado AND COALESCE(n.cantidadFallos, 0) < :maxFallos ORDER BY n.id DESC")
    List<Notificacion> findPendientesDeReintento(
            @Param("estado") TipoEstadoNotificacion estado,
            @Param("maxFallos") int maxFallos,
            Pageable pageable
    );

    @Query("SELECT n FROM Notificacion n WHERE n.estadoActual = :estado AND COALESCE(n.cantidadFallos, 0) = :fallosExactos AND (n.intentadoAlternativo IS NULL OR n.intentadoAlternativo = false) ORDER BY n.id DESC")
    List<Notificacion> findPendientesDeMedioAlternativo(
            @Param("estado") TipoEstadoNotificacion estado,
            @Param("fallosExactos") int fallosExactos,
            Pageable pageable
    );
}
