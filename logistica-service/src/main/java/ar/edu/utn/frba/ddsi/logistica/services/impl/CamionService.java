package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.CamionCreateDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.CamionDTO;
import ar.edu.utn.frba.ddsi.logistica.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.logistica.mappers.ICamionMapper;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;

import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.ICamionRepository;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IEntregaRepository;
import ar.edu.utn.frba.ddsi.logistica.services.interfaces.ICamionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CamionService implements ICamionService {
    private final ICamionRepository camionRepo;
    private final IEntregaRepository entregaRepository;
    private final ICamionMapper mapper;

    @Override
    public CamionDTO obtenerPorId(String id) {
        return mapper.toDTO(getCamionOrThrow(id));
    }

    @Override
    public List<CamionDTO> obtenerTodos() {
        List<Entrega> todasLasEntregas = entregaRepository.findAll();

        return camionRepo.findAll().stream().map(camion -> {
            // Buscamos si este camión tiene una entrega activa
            String descripcionDonacion = todasLasEntregas.stream()
                    .filter(e -> e.getCamionResponsable() != null
                            && e.getCamionResponsable().getId().equals(camion.getId()))
                    .map(e -> e.getDonacion() != null
                            ? "Donación #" + e.getDonacion().getIdDonacion()
                            : "Sin asignar")
                    .findFirst()
                    .orElse("Sin asignar");

            // Retornamos el CamionDTO existente con la descripción integrada
            return new CamionDTO(
                    camion.getId(),
                    camion.getPatente(),
                    camion.getCapacidadVolumen(),
                    camion.getAltura(),
                    camion.getCapacidadCarga(),
                    camion.getEstaEnDeposito(),
                    camion.getConductor(),
                    descripcionDonacion, // <-- Se lo pasamos directo al DTO que ya usa la tabla
                    camion.getUbicacionActual() != null ? camion.getUbicacionActual().getLatitud() : null,
                    camion.getUbicacionActual() != null ? camion.getUbicacionActual().getLongitud() : null,
                    camion.getCodigo(), camion.getConductor(), camion.getEstado(), camion.isDisponibleParaPlanificacion()
            );
        }).toList();
    }


    @Override
    public CamionDTO crear(CamionCreateDTO input) {
        Camion camion = new Camion();
        camion.modificar(input.codigo(), input.patente(), input.capacidadCarga(), input.capacidadVolumen(), input.altura());
        camion.setEstaEnDeposito(true);

        Camion camionGuardado = camionRepo.save(camion);
        System.out.println("DEBUG: Entidad guardada - Patente: " + camionGuardado.getPatente());
        return mapper.toDTO(camionGuardado);
    }

    public CamionDTO modificar(String id, CamionCreateDTO input) {
        Camion camion = getCamionOrThrow(id);
        camion.modificar(input.codigo(), input.patente(), input.capacidadCarga(), input.capacidadVolumen(), input.altura());
        return mapper.toDTO(camionRepo.save(camion));
    }

    public void eliminarPorIdOPatente(String referencia) {
        Camion camion = camionRepo.findById(referencia).orElseGet(() -> camionRepo.findByPatente(referencia)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el camión " + referencia)));
        camion.validarSinTrabajoAsignado();
        camionRepo.delete(camion);
    }

    public CamionDTO registrarRegresoAlDeposito(String id) {
        Camion camion = getCamionOrThrow(id);
        camion.registrarRegresoAlDeposito();
        return mapper.toDTO(camionRepo.save(camion));
    }

    public CamionDTO asignarConductor(String id, String usuario) {
        Camion camion = getCamionOrThrow(id);
        camion.asignarConductor(usuario);
        return mapper.toDTO(camionRepo.save(camion));
    }

    @Override
    public void eliminar(String id) { // Cambiado a String
        Camion camion = getCamionOrThrow(id);
        camionRepo.delete(camion);
    }
    public void eliminarPorPatente(String patente) {
        Camion camion = camionRepo.findByPatente(patente)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el camión con patente " + patente));
        camionRepo.delete(camion);
    }
    private Camion getCamionOrThrow(String id) { // Cambiado a String
        return camionRepo.findById(id) // Ahora funciona directo porque el repo usa String
                .orElseThrow(() ->
                        new ResourceNotFoundException("No se encontró camion con id " + id));
    }

}