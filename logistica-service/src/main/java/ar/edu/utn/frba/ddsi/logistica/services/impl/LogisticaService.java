package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.CamionCreateDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.UbicacionInputDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.CamionDTO;
import ar.edu.utn.frba.ddsi.logistica.mappers.ICamionMapper;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
import ar.edu.utn.frba.ddsi.logistica.repositories.impl.CamionRepository;
import ar.edu.utn.frba.ddsi.logistica.services.interfaces.ILogisticaService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LogisticaService implements ILogisticaService {
    private final CamionRepository camionRepo;
    private final ICamionMapper mapper; // Inyectamos el Mapper

    @Autowired
    public LogisticaService(CamionRepository camionRepo, ICamionMapper mapper) {
        this.camionRepo = camionRepo;
        this.mapper = mapper;
    }

    @Transactional
    public CamionDTO registrarCamion(CamionCreateDTO input) {
        // Convertimos el DTO de creación a Entidad
        Camion camion = mapper.toEntityFromCreate(input);
        camion.setEstaEnDeposito(true);

        // Guardamos y obtenemos el objeto con ID generado
        Camion camionGuardado = camionRepo.save(camion);

        // Retornamos el DTO convertido por el mapper
        return mapper.toDTO(camionGuardado);
    }

    public List<CamionDTO> listarCamiones() {
        // Usamos el mapper dentro del stream
        return camionRepo.findAll().stream()
                .map(mapper::toDTO)
                .toList();
    }

    @Transactional
    public void eliminarCamion(Long id) {
        if (!camionRepo.existsById(id)) {
            throw new RuntimeException("No se encontró el camión con ID: " + id);
        }
        camionRepo.deleteById(id);
    }

    @Override
    public void recibirUbicacion(Long camionId, UbicacionInputDTO ubicacion) {
        // TODO: agregar a clase camion ubicacion
    }
}