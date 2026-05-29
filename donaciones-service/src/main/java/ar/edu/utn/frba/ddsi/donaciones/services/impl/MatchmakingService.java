package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Matchmaking.procesoMatchmaking;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IEntidadBeneficiariaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MatchmakingService {

    private final procesoMatchmaking matchmaking;
    private final IDonacionRepository donacionRepository; // Uso de la interfaz
    private final IEntidadBeneficiariaRepository entidadRepository;   // Uso de la interfaz

    @Scheduled(cron = "0 0 0 * * ?") // 12 de la noche diaria
    public void ejecutarMatchmakingDiario() {
        System.out.println("Cron activado (00:00 AM) - Ejecutando proceso diario...");

        List<Donacion> donaciones = donacionRepository.findDonacionesPendientes();
        List<EntidadBeneficiaria> entidades = entidadRepository.findAll();

        if (donaciones.isEmpty()) return;

        // Procesamos el lote en una sola línea
        for (Donacion d : donaciones) matchmaking.procesarDonacion(d, entidades);
    }
}