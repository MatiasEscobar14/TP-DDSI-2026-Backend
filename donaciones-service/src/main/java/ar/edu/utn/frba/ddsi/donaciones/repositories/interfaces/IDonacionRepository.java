package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface IDonacionRepository extends JpaRepository<Donacion, Long> {

  @Query("""
      SELECT d FROM Donacion d
      WHERE (:estado IS NULL OR d.estado = :estado)
        AND (:desde IS NULL OR d.fechaCreacion >= :desde)
      ORDER BY d.fechaCreacion DESC
      """)
  List<Donacion> buscar(@Param("estado") EstadoDonacion estado,
                        @Param("desde") LocalDateTime desde,
                        Limit limite);

  long countByEstado(EstadoDonacion estado);

  long countByFechaCreacionGreaterThanEqual(LocalDateTime desde);
}
