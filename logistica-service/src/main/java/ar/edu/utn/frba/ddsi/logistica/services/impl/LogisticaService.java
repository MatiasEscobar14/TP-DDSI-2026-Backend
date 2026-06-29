package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.CamionCreateDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.CamionDTO;
import ar.edu.utn.frba.ddsi.logistica.mappers.ICamionMapper;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
import ar.edu.utn.frba.ddsi.logistica.repositories.impl.CamionRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
@Service
public class LogisticaService {
    private final CamionRepository camionRepo;
    private final ICamionMapper mapper;

    @Autowired
    public LogisticaService(CamionRepository camionRepo, ICamionMapper mapper) {
        this.camionRepo = camionRepo;
        this.mapper = mapper;
    }

    public CamionDTO registrarCamion(CamionCreateDTO input) {
        Camion camion = mapper.toEntityFromCreate(input);
        camion.setEstaEnDeposito(true);
        Camion camionGuardado = camionRepo.save(camion);
        return mapper.toDTO(camionGuardado);
    }

    public List<CamionDTO> listarCamiones() {
        return camionRepo.findAll().stream()
                .map(mapper::toDTO)
                .toList();
    }

    public void eliminarCamion(Long id) {
        if (!camionRepo.existsById(id)) {
            throw new RuntimeException("No se encontró el camión con ID: " + id);
        }
        camionRepo.deleteById(id);
    }
}
