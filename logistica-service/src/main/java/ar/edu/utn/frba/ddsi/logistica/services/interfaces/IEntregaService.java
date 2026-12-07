package ar.edu.utn.frba.ddsi.logistica.services.interfaces;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.NoRecibidaDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.VolverPendienteDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.EntregaDTO;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface IEntregaService {
  List<EntregaDTO> obtenerTodas();
  EntregaDTO obtenerPorId(String id);
  Resource obtenerFoto(String id, int indice);
  EntregaDTO confirmarRecepcion(String id, List<MultipartFile> fotos, String usuarioResponsable);
  EntregaDTO marcarNoRecibida(String id, NoRecibidaDTO dto);
  EntregaDTO volverAPendiente(String id, VolverPendienteDTO dto);
}