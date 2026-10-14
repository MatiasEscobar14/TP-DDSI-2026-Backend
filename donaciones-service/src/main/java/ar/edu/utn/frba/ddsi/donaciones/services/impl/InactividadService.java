package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.events.dto.InactividadDonanteDomainEvent;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaJuridicaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Transactional
@Service
@RequiredArgsConstructor
public class InactividadService {

    private final IPersonaHumanaRepository humanaRepository;
    private final IPersonaJuridicaRepository juridicaRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Scheduled(cron = "0 0 0 * * *")
    public void verificarInactividad() {
        LocalDateTime limite = LocalDateTime.now().minusDays(20);

        humanaRepository.findAll().stream()
                .filter(p -> p.getFechaUltimaInteraccion().isBefore(limite))
                .forEach(p -> eventPublisher.publishEvent(new InactividadDonanteDomainEvent(p.getNombreCompleto(), p.getContactos(), p.getUsuarioId())));

        juridicaRepository.findAll().stream()
                .filter(p -> p.getFechaUltimaInteraccion().isBefore(limite))
                .forEach(p -> eventPublisher.publishEvent(new InactividadDonanteDomainEvent(p.getRazonSocial(), p.getContactos(), p.getUsuarioId())));
    }
}
