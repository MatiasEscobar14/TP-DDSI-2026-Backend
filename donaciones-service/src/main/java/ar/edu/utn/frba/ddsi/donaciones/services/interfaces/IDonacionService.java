package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.CambioEstadoDonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionFiltroDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.RegistroDonacionDTO;

import ar.edu.utn.frba.ddsi.donaciones.events.dto.CambioEstadoDonacionEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface IDonacionService {
  RegistroDonacionDTO crear(DonacionCreateDTO dto, List<MultipartFile> fotos, String usuarioResponsable);
  DonacionDTO obtenerPorId(Long id);
  Page<DonacionDTO> obtener(DonacionFiltroDTO filtro, Pageable pageable);
  List<DonacionDTO> obtenerDePersonaHumana(Long idPersona, DonacionFiltroDTO filtro);
  List<DonacionDTO> obtenerDePersonaJuridica(Long idPersona, DonacionFiltroDTO filtro);
  List<DonacionDTO> obtenerDeEntidad(Long idEntidad, DonacionFiltroDTO filtro);
  DonacionDTO actualizar(Long id, DonacionUpdateDTO dto);
  void eliminar(Long id);
  DonacionDTO cambiarEstado(Long id, CambioEstadoDonacionDTO dto, String usuarioResponsable);
  void nuevoEstado(CambioEstadoDonacionEvent event);
}
