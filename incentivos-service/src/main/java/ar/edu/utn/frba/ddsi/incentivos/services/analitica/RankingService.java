package ar.edu.utn.frba.ddsi.incentivos.services.analitica;

import ar.edu.utn.frba.ddsi.incentivos.models.analitica.*;
import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.*;
import ar.edu.utn.frba.ddsi.incentivos.repositories.analitica.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;

@Service
@RequiredArgsConstructor
public class RankingService {
    private final IRankingMensualRepository rankings;
    private final IActividadMensualRepository actividades;
    private final TransactionTemplate transacciones;
    private final Clock reloj;

    @Transactional(readOnly = true)
    public RankingMensual calcularActual() {
        return calcular(Periodo.de(LocalDate.now(reloj)));
    }

    private RankingMensual calcular(Periodo periodo) {
        return RankingMensual.generar(periodo, actividades.actividadEntre(periodo.inicio(), periodo.finExclusivo()),
                LocalDateTime.now(reloj));
    }

    public RankingResponse generar(Periodo periodo) {
        periodo.exigirCerrado(Periodo.de(LocalDate.now(reloj)));
        try {
            return transacciones.execute(status -> {
                RankingMensual ranking = rankings.findById(periodo).orElseGet(() -> rankings.saveAndFlush(calcular(periodo)));
                return RankingResponse.de(ranking, false);
            });
        } catch (DataIntegrityViolationException ex) {
            // La PK compuesta protege también frente a dos instancias generando el mismo mes.
            RankingResponse existente = transacciones.execute(status -> rankings.findById(periodo)
                    .map(r -> RankingResponse.de(r, false)).orElse(null));
            if (existente == null) throw ex;
            return existente;
        }
    }

    @Transactional(readOnly = true)
    public RankingResponse consultar(Periodo periodo) {
        return rankings.findById(periodo).map(r -> RankingResponse.de(r, false))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ranking todavía no generado"));
    }

    @Transactional(readOnly = true)
    public Page<RankingResumenResponse> historial(int pagina, int cantidad) {
        if (pagina < 0 || cantidad < 1 || cantidad > 100) throw new IllegalArgumentException("Paginación inválida (tamaño entre 1 y 100)");
        return rankings.findAll(PageRequest.of(pagina, cantidad, Sort.by(Sort.Direction.DESC, "periodo.anio", "periodo.mes")))
                .map(RankingResumenResponse::de);
    }
}
