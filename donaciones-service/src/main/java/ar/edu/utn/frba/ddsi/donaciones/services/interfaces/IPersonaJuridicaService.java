package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaJuridica.PersonaJuridicaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaJuridica.PersonaJuridicaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.PersonaJuridicaDTO;
import java.util.List;

public interface IPersonaJuridicaService {
  List<PersonaJuridicaDTO> obtenerTodas(Long usuarioId);
  PersonaJuridicaDTO obtenerPorId(Long id);
  PersonaJuridicaDTO crear(PersonaJuridicaCreateDTO dto, Long usuarioId);
  PersonaJuridicaDTO registrarPresencialmente(PersonaJuridicaCreateDTO dto);
  PersonaJuridicaDTO actualizar(Long id, PersonaJuridicaUpdateDTO dto);
  void eliminar(Long id);
}
