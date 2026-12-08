package ar.edu.utn.frba.ddsi.incentivos.services.incentivos;

import ar.edu.utn.frba.ddsi.incentivos.repositories.donante.IDonanteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class VigenciaMisionesJob {
    private final IDonanteRepository donantes;
    private final TransactionTemplate transacciones;

    @Scheduled(fixedDelayString = "${incentivos.rachas.intervalo-ms:60000}")
    public void actualizarVigencia() {
        for (Long id : donantes.findIdsConRachaActiva()) {
            transacciones.executeWithoutResult(status -> donantes.findByIdForUpdate(id)
                    .ifPresent(d -> d.actualizarVigencia(LocalDate.now())));
        }
    }
}
