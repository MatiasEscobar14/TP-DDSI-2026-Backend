package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.output.RegistroDonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.IDonacionMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.RegistroDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IRegistroDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IRegistroDonacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Transactional
@Service
@RequiredArgsConstructor
public class RegistroDonacionService implements IRegistroDonacionService {
    private final IRegistroDonacionRepository registroDonacionRepository;
    private final IDonacionMapper mapper;

    @Override
    public RegistroDonacionDTO obtenerPorId(Long id) {

        RegistroDonacion registroDonacion =
                registroDonacionRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Registro de donacion no encontrado: " + id
                                )
                        );

        return mapper.toDTO(registroDonacion);
    }
}
