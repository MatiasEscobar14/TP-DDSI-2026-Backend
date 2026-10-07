package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.CambioEstadoDonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.RegistroDonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;

import java.time.LocalDate;
import java.util.List;

public interface IDonacionService {
  RegistroDonacionDTO crear(DonacionCreateDTO dto);
  DonacionDTO obtenerPorId(Long id);
  List<DonacionDTO> obtener(EstadoDonacion estado, LocalDate desde, Integer limite);
  DonacionDTO actualizar(Long id, DonacionUpdateDTO dto);
  void eliminar(Long id);
  DonacionDTO cambiarEstado(Long id, CambioEstadoDonacionDTO dto);
}
