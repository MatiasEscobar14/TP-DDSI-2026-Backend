package ar.edu.utn.frba.ddsi.logistica.services.interfaces;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.NoRecibidaDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.VolverPendienteDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.RecepcionDTO;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface IEntregaService {
  Page<EntregaDTO> obtenerTodas(Pageable pageable);
  EntregaDTO obtenerPorId(String id);
  Resource obtenerFoto(String id, int indice);
  List<RecepcionDTO> obtenerRecepciones(List<Long> idsDonacion);
  Resource obtenerFotoDeRecepcion(Long idDonacion, int indice);
  EntregaDTO confirmarRecepcion(String id, List<MultipartFile> fotos, String usuarioResponsable);
  EntregaDTO marcarNoRecibida(String id, NoRecibidaDTO dto);
  EntregaDTO volverAPendiente(String id, VolverPendienteDTO dto);
}