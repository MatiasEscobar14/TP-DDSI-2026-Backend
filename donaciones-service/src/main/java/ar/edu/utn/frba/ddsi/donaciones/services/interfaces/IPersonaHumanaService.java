package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaHumana.PersonaHumanaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaHumana.PersonaHumanaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.PersonaHumanaDTO;
import java.util.List;

public interface IPersonaHumanaService {
    List<PersonaHumanaDTO> obtenerTodas(Long usuarioId);
    PersonaHumanaDTO obtenerPorId(Long id);
    PersonaHumanaDTO crear(PersonaHumanaCreateDTO dto, Long usuarioId);
    PersonaHumanaDTO registrarPresencialmente(PersonaHumanaCreateDTO dto);
    PersonaHumanaDTO actualizar(Long id, PersonaHumanaUpdateDTO dto);
    void eliminar(Long id);
}
