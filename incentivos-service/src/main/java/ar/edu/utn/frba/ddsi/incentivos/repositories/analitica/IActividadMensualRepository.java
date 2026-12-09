package ar.edu.utn.frba.ddsi.incentivos.repositories.analitica;

import ar.edu.utn.frba.ddsi.incentivos.models.analitica.ActividadMensualDonante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.progreso.ProgresoMision;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface IActividadMensualRepository extends JpaRepository<ProgresoMision, Long> {
    @Query("select new ar.edu.utn.frba.ddsi.incentivos.models.analitica.ActividadMensualDonante("
            + "p.donante.id, p.donante.nombre, count(p)) from ProgresoMision p "
            + "where p.completada = true and p.fechaCompletada >= :inicio and p.fechaCompletada < :fin "
            + "group by p.donante.id, p.donante.nombre")
    List<ActividadMensualDonante> actividadEntre(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);
}
