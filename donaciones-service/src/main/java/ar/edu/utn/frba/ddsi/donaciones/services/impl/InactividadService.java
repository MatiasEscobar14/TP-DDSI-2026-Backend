package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaJuridicaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class InactividadService {

    private final IPersonaHumanaRepository humanaRepository;
    private final IPersonaJuridicaRepository juridicaRepository;

    // Ejecuta todos los días a las 00:00
    @Scheduled(cron = "0 0 0 * * *")
    public void verificarInactividad() {
        LocalDateTime limite = LocalDateTime.now().minusDays(20);

        humanaRepository.findAll().stream()
                .filter(p -> p.getFechaUltimaInteraccion().isBefore(limite))
                .forEach(PersonaHumana::notificarInactividad);

        juridicaRepository.findAll().stream()
                .filter(p -> p.getFechaUltimaInteraccion().isBefore(limite))
                .forEach(PersonaJuridica::notificarInactividad);
    }
}
