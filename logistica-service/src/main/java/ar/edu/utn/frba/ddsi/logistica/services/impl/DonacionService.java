package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.events.dto.DonacionRegistradaEvent;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donante;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IDonacionRepository;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IDonanteRepository;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IEntidadesBeneficiariasRepository;
import ar.edu.utn.frba.ddsi.logistica.services.interfaces.IDonacionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class DonacionService implements IDonacionService {

    private final IDonacionRepository donacionRepository;
    private final IEntidadesBeneficiariasRepository entidadesBeneficiariasRepository;
    private final IDonanteRepository donanteRepository;

    public DonacionService(IDonacionRepository donacionRepository,
                           IEntidadesBeneficiariasRepository entidadesBeneficiariasRepository,
                           IDonanteRepository donanteRepository) {
        this.donacionRepository = donacionRepository;
        this.entidadesBeneficiariasRepository = entidadesBeneficiariasRepository;
        this.donanteRepository = donanteRepository;
    }

    public void registrarDonacion(DonacionRegistradaEvent donacionRegistradaEvent){
        Donante donante = donanteRepository.findById(donacionRegistradaEvent.donanteId())
                .orElseThrow(() -> new RuntimeException("Donante no encontrado"));

        EntidadBeneficiaria entidadBeneficiaria = entidadesBeneficiariasRepository.findById(donacionRegistradaEvent.entidadAsignadaId())
                .orElseThrow(() -> new RuntimeException("Entidad no encontrada"));

        EstadoDonacion estado;
        try {
            estado = EstadoDonacion.valueOf(donacionRegistradaEvent.estado());
        } catch (IllegalArgumentException ex) {
            log.error("Estado desconocido: {}", donacionRegistradaEvent.estado());
            throw ex;
        }

        Donacion donacion = new Donacion(
                donacionRegistradaEvent.donacionId(),
                donacionRegistradaEvent.bienes(),
                entidadBeneficiaria,
                estado,
                donante
        );

        donacionRepository.save(donacion);
    }
}