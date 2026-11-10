package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.CamionCreateDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.CamionDTO;
import ar.edu.utn.frba.ddsi.logistica.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.logistica.mappers.ICamionMapper;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;

import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.ICamionRepository;
import ar.edu.utn.frba.ddsi.logistica.services.interfaces.ICamionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CamionService implements ICamionService {
    private final ICamionRepository camionRepo;
    private final ICamionMapper mapper;

    @Override
    public CamionDTO obtenerPorId(String id) {
        return mapper.toDTO(getCamionOrThrow(id));
    }

    @Override
    public List<CamionDTO> obtenerTodos() {
        return camionRepo.findAll().stream()
                .map(mapper::toDTO)
                .toList();
    }

    @Override
    public CamionDTO crear(CamionCreateDTO input) {
        Camion camion = new Camion();

        // Ya no seteamos ningún id manual, MongoDB genera el _id automáticamente al guardar
        camion.setCodigo(input.codigo());
        camion.setPatente(input.patente());
        camion.setCapacidadVolumen(input.capacidadVolumen());
        camion.setAltura(input.altura());
        camion.setCapacidadCarga(input.capacidadCarga());
        camion.setEstaEnDeposito(true);

        Camion camionGuardado = camionRepo.save(camion);
        System.out.println("DEBUG: Entidad guardada - Patente: " + camionGuardado.getPatente());
        return mapper.toDTO(camionGuardado);
    }

    public CamionDTO registrarRegresoAlDeposito(String id) {
        Camion camion = getCamionOrThrow(id);
        camion.registrarRegresoAlDeposito();
        return mapper.toDTO(camionRepo.save(camion));
    }

    @Override
    public void eliminar(String id) { // Cambiado a String
        Camion camion = getCamionOrThrow(id);
        camionRepo.delete(camion);
    }

    private Camion getCamionOrThrow(String id) { // Cambiado a String
        return camionRepo.findById(id) // Ahora funciona directo porque el repo usa String
                .orElseThrow(() ->
                        new ResourceNotFoundException("No se encontró camion con id " + id));
    }
}