package ar.edu.utn.frba.ddsi.logistica.services.interfaces;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.ConfirmarRecepcionDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.NoRecibidaDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.VolverPendienteDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.EntregaDTO;
import java.util.List;

public interface IEntregaService {
  List<EntregaDTO> obtenerTodas();
  EntregaDTO obtenerPorId(Long id);
  EntregaDTO confirmarRecepcion(Long id, ConfirmarRecepcionDTO dto);
  EntregaDTO marcarNoRecibida(Long id, NoRecibidaDTO dto);
  EntregaDTO volverAPendiente(Long id, VolverPendienteDTO dto);
}
