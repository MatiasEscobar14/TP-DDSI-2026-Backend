package ar.edu.utn.frba.ddsi.incentivos.repositories.donante;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IDonanteRepository extends JpaRepository<Donante, Long> {
    boolean existsByIdAndUsuarioId(Long id, Long usuarioId);
    @org.springframework.data.jpa.repository.Query("select distinct p.donante.id from ProgresoRacha p "
            + "where p.completada = false and p.progresoActual > 0")
    java.util.List<Long> findIdsConRachaActiva();
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select d from Donante d where d.id = :id")
    java.util.Optional<Donante> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") Long id);
}
