package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Foto;
import org.springframework.web.multipart.MultipartFile;

public interface IFileStorageService {
  void validar(MultipartFile archivo);
  Foto guardar(MultipartFile archivo, String detalle);
}
