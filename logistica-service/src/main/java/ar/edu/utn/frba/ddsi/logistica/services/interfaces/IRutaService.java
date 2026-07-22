package ar.edu.utn.frba.ddsi.logistica.services.interfaces;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.IniciarRutaDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.RespuestaRutaDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.RutaDTO;
import java.util.List;

public interface IRutaService {
  RutaDTO iniciarRuta(Long id, IniciarRutaDTO dto);
  RutaDTO obtenerPorId(Long id);
  List<RutaDTO> obtenerTodas();
}
