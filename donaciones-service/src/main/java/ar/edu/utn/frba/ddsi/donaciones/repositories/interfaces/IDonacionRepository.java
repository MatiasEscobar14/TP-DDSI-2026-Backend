package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.proyecciones.ConteoMensual;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
public interface IDonacionRepository extends JpaRepository<Donacion, Long> {

  /**
   - Donaciones que cumplen los filtros (los nulos se ignoran), de la mas reciente a la mas antigua,
   - con sus bienes, subcategoria, entidad asignada e historial ya cargados.
   - Se resuelve en dos consultas: traer bienes e historial en la misma repetiria los bienes
   - (producto cartesiano entre las dos colecciones).
   */
  default List<Donacion> buscar(EstadoDonacion estado, LocalDateTime desde, Long categoriaId,
                                Long subcategoriaId, String texto, Long donanteHumanoId,
                                Long donanteJuridicoId, Long entidadId, Limit limite) {
    List<Donacion> donaciones = buscarConBienes(estado, desde, categoriaId, subcategoriaId, texto,
            donanteHumanoId, donanteJuridicoId, entidadId, limite);
    if (!donaciones.isEmpty()) {
      cargarHistoriales(donaciones);
    }
    return donaciones;
  }

  default Page<Donacion> buscarPaginado(EstadoDonacion estado, LocalDateTime desde, Long categoriaId,
                                        Long subcategoriaId, String texto, Long donanteHumanoId,
                                        Long donanteJuridicoId, Long entidadId, Pageable pageable) {
    Page<Long> paginaIds = buscarIdsPaginados(estado, desde, categoriaId, subcategoriaId, texto,
            donanteHumanoId, donanteJuridicoId, entidadId, pageable);
    if (paginaIds.isEmpty()) {
      return Page.empty(pageable);
    }

    List<Donacion> donaciones = buscarPorIdsConBienes(paginaIds.getContent());
    cargarHistoriales(donaciones);
    return new PageImpl<>(donaciones, pageable, paginaIds.getTotalElements());
  }

  @Query("""
      SELECT DISTINCT d FROM Donacion d
        JOIN FETCH d.subCategoria s
        JOIN FETCH s.categoria c
        LEFT JOIN FETCH d.entidadAsignada e
        LEFT JOIN FETCH d.bienes
        LEFT JOIN d.donanteHumano dh
        LEFT JOIN d.donanteJuridico dj
      WHERE (:estado IS NULL OR d.estado = :estado)
        AND (:entidadId IS NULL OR e.id = :entidadId)
        AND (:donanteHumanoId IS NULL OR dh.id = :donanteHumanoId)
        AND (:donanteJuridicoId IS NULL OR dj.id = :donanteJuridicoId)
        AND (:desde IS NULL OR d.fechaCreacion >= :desde)
        AND (:categoriaId IS NULL OR c.id = :categoriaId)
        AND (:subcategoriaId IS NULL OR s.id = :subcategoriaId)
        AND (:texto IS NULL OR TRIM(:texto) = ''
             OR LOWER(d.descripcion) LIKE CONCAT('%', LOWER(REPLACE(REPLACE(REPLACE(TRIM(:texto), '!', '!!'), '%', '!%'), '_', '!_')), '%') ESCAPE '!'
             OR EXISTS (SELECT b FROM Bien b WHERE b.donacion = d
                        AND LOWER(b.descripcion) LIKE CONCAT('%', LOWER(REPLACE(REPLACE(REPLACE(TRIM(:texto), '!', '!!'), '%', '!%'), '_', '!_')), '%') ESCAPE '!'))
      ORDER BY d.fechaCreacion DESC
      """)
  List<Donacion> buscarConBienes(@Param("estado") EstadoDonacion estado,
                                 @Param("desde") LocalDateTime desde,
                                 @Param("categoriaId") Long categoriaId,
                                 @Param("subcategoriaId") Long subcategoriaId,
                                 @Param("texto") String texto,
                                 @Param("donanteHumanoId") Long donanteHumanoId,
                                 @Param("donanteJuridicoId") Long donanteJuridicoId,
                                 @Param("entidadId") Long entidadId,
                                 Limit limite);

  @Query(
          value = """
          SELECT d.id FROM Donacion d
            JOIN d.subCategoria s
            JOIN s.categoria c
            LEFT JOIN d.entidadAsignada e
            LEFT JOIN d.donanteHumano dh
            LEFT JOIN d.donanteJuridico dj
          WHERE (:estado IS NULL OR d.estado = :estado)
            AND (:entidadId IS NULL OR e.id = :entidadId)
            AND (:donanteHumanoId IS NULL OR dh.id = :donanteHumanoId)
            AND (:donanteJuridicoId IS NULL OR dj.id = :donanteJuridicoId)
            AND (:desde IS NULL OR d.fechaCreacion >= :desde)
            AND (:categoriaId IS NULL OR c.id = :categoriaId)
            AND (:subcategoriaId IS NULL OR s.id = :subcategoriaId)
            AND (:texto IS NULL OR TRIM(:texto) = ''
                 OR LOWER(d.descripcion) LIKE CONCAT('%', LOWER(REPLACE(REPLACE(REPLACE(TRIM(:texto), '!', '!!'), '%', '!%'), '_', '!_')), '%') ESCAPE '!'
                 OR EXISTS (SELECT b FROM Bien b WHERE b.donacion = d
                            AND LOWER(b.descripcion) LIKE CONCAT('%', LOWER(REPLACE(REPLACE(REPLACE(TRIM(:texto), '!', '!!'), '%', '!%'), '_', '!_')), '%') ESCAPE '!'))
          ORDER BY d.fechaCreacion DESC
          """,
          countQuery = """
          SELECT COUNT(d.id) FROM Donacion d
            JOIN d.subCategoria s
            JOIN s.categoria c
            LEFT JOIN d.entidadAsignada e
            LEFT JOIN d.donanteHumano dh
            LEFT JOIN d.donanteJuridico dj
          WHERE (:estado IS NULL OR d.estado = :estado)
            AND (:entidadId IS NULL OR e.id = :entidadId)
            AND (:donanteHumanoId IS NULL OR dh.id = :donanteHumanoId)
            AND (:donanteJuridicoId IS NULL OR dj.id = :donanteJuridicoId)
            AND (:desde IS NULL OR d.fechaCreacion >= :desde)
            AND (:categoriaId IS NULL OR c.id = :categoriaId)
            AND (:subcategoriaId IS NULL OR s.id = :subcategoriaId)
            AND (:texto IS NULL OR TRIM(:texto) = ''
                 OR LOWER(d.descripcion) LIKE CONCAT('%', LOWER(REPLACE(REPLACE(REPLACE(TRIM(:texto), '!', '!!'), '%', '!%'), '_', '!_')), '%') ESCAPE '!'
                 OR EXISTS (SELECT b FROM Bien b WHERE b.donacion = d
                            AND LOWER(b.descripcion) LIKE CONCAT('%', LOWER(REPLACE(REPLACE(REPLACE(TRIM(:texto), '!', '!!'), '%', '!%'), '_', '!_')), '%') ESCAPE '!'))
          """
  )
  Page<Long> buscarIdsPaginados(@Param("estado") EstadoDonacion estado,
                                @Param("desde") LocalDateTime desde,
                                @Param("categoriaId") Long categoriaId,
                                @Param("subcategoriaId") Long subcategoriaId,
                                @Param("texto") String texto,
                                @Param("donanteHumanoId") Long donanteHumanoId,
                                @Param("donanteJuridicoId") Long donanteJuridicoId,
                                @Param("entidadId") Long entidadId,
                                Pageable pageable);

  @Query("""
      SELECT DISTINCT d FROM Donacion d
        JOIN FETCH d.subCategoria s
        JOIN FETCH s.categoria c
        LEFT JOIN FETCH d.entidadAsignada e
        LEFT JOIN FETCH d.bienes
        LEFT JOIN d.donanteHumano dh
        LEFT JOIN d.donanteJuridico dj
      WHERE d.id IN :ids
      ORDER BY d.fechaCreacion DESC
      """)
  List<Donacion> buscarPorIdsConBienes(@Param("ids") List<Long> ids);

  /**
   - Inicializa el historial de las donaciones recibidas, que ya estan en el contexto de persistencia
   - (por eso se ignora el resultado).
   */
  @Query("SELECT DISTINCT d FROM Donacion d LEFT JOIN FETCH d.historialEstados WHERE d IN :donaciones")
  List<Donacion> cargarHistoriales(@Param("donaciones") List<Donacion> donaciones);

  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @Query("select d from Donacion d where d.id = :id")
  java.util.Optional<Donacion> findByIdForUpdate(@Param("id") Long id);

  List<Donacion> findByEstado(EstadoDonacion estado);

  long countByEstado(EstadoDonacion estado);

  long countByFechaCreacionGreaterThanEqual(LocalDateTime desde);

  @Query("""
      SELECT new ar.edu.utn.frba.ddsi.donaciones.repositories.proyecciones.ConteoMensual(
               YEAR(d.fechaCreacion), MONTH(d.fechaCreacion), COUNT(d))
      FROM Donacion d
      WHERE d.fechaCreacion >= :desde
      GROUP BY YEAR(d.fechaCreacion), MONTH(d.fechaCreacion)
      """)
  List<ConteoMensual> contarCreadasPorMes(@Param("desde") LocalDateTime desde);

  // Cuenta por mes las donaciones que pasaron al estado indicado, segun la fecha de cambio del historial.
  @Query("""
      SELECT new ar.edu.utn.frba.ddsi.donaciones.repositories.proyecciones.ConteoMensual(
               YEAR(h.fechaCambio), MONTH(h.fechaCambio), COUNT(DISTINCT d))
      FROM Donacion d JOIN d.historialEstados h
      WHERE h.estadoNuevo = :estado AND h.fechaCambio >= :desde
      GROUP BY YEAR(h.fechaCambio), MONTH(h.fechaCambio)
      """)
  List<ConteoMensual> contarPasajesAEstadoPorMes(@Param("estado") EstadoDonacion estado,
                                                 @Param("desde") LocalDateTime desde);
}