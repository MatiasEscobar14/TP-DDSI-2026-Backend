package ar.edu.utn.frba.ddsi.donaciones.controllers.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaJuridica.PersonaJuridicaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaJuridica.PersonaJuridicaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.PersonaJuridicaDTO;

import java.util.List;

public interface IPersonaJuridicaController {
  List<PersonaJuridicaDTO> obtenerTodas();
  PersonaJuridicaDTO obtenerPorId(Long id);
  PersonaJuridicaDTO crear(PersonaJuridicaCreateDTO dto);
  PersonaJuridicaDTO actualizar(Long id, PersonaJuridicaUpdateDTO dto);
  void eliminar(Long id);
}