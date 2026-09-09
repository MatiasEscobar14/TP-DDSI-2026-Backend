package ar.edu.utn.frba.ddsi.logistica.services.interfaces;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.IniciarRutaDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.RespuestaRutaDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.RutaDTO;
import java.util.List;
public interface IRutaService {
  RutaDTO iniciarRuta(String id, IniciarRutaDTO dto); // Cambiado a String
  RutaDTO obtenerPorId(String id);                    // Cambiado a String
  List<RutaDTO> obtenerTodas();
}