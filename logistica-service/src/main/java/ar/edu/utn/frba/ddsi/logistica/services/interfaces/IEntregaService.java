package ar.edu.utn.frba.ddsi.logistica.services.interfaces;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.NoRecibidaDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.VolverPendienteDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.EntregaDTO;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface IEntregaService {
  List<EntregaDTO> obtenerTodas();
  EntregaDTO obtenerPorId(Long id);
  public EntregaDTO confirmarRecepcion(Long id, List<MultipartFile> fotos, String usuarioResponsable);
  EntregaDTO marcarNoRecibida(Long id, NoRecibidaDTO dto);
  EntregaDTO volverAPendiente(Long id, VolverPendienteDTO dto);
}
