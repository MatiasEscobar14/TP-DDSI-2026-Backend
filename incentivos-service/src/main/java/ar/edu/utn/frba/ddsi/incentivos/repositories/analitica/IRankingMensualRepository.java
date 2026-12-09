package ar.edu.utn.frba.ddsi.incentivos.repositories.analitica;

import ar.edu.utn.frba.ddsi.incentivos.models.analitica.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IRankingMensualRepository extends JpaRepository<RankingMensual, Periodo> {}
