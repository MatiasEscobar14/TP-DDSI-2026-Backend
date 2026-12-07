package ar.edu.utn.frba.ddsi.logistica.services.interfaces;

import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Foto;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface IFileStorageService {
  List<Foto> guardarFotos(List<MultipartFile> archivos);
  Resource cargarFoto(Foto foto);
}
