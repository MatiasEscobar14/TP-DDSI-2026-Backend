package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Foto;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IFileStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Guarda las fotos de los bienes en una carpeta local. Se sirven en /donaciones-service/images/** (ver ImagesConfig)
 * y la Foto guarda la URL completa, porque la muestra el navegador desde otro origen.
 */
@Service
public class FileStorageService implements IFileStorageService {

  private static final long TAMANIO_MAXIMO = 5L * 1024 * 1024;

  private final Path directorio;
  private final String urlPublica;

  public FileStorageService(@Value("${donaciones.images.directorio}") String directorio,
                            @Value("${donaciones.images.url-publica}") String urlPublica) throws IOException {
    this.directorio = Path.of(directorio);
    this.urlPublica = urlPublica;
    Files.createDirectories(this.directorio);
  }

  @Override
  public void validar(MultipartFile archivo) {
    if (archivo == null || archivo.isEmpty()) {
      throw new BusinessException("La foto está vacía");
    }
    String tipo = archivo.getContentType();
    if (tipo == null || !tipo.startsWith("image/")) {
      throw new BusinessException("Solo se permiten imágenes: " + archivo.getOriginalFilename());
    }
    if (archivo.getSize() > TAMANIO_MAXIMO) {
      throw new BusinessException("La imagen " + archivo.getOriginalFilename() + " supera los 5 MB");
    }
  }

  @Override
  public Foto guardar(MultipartFile archivo, String detalle) {
    validar(archivo);

    // El nombre lo genera el servicio: el del usuario puede repetirse o traer rutas
    String extension = obtenerExtension(archivo.getOriginalFilename());
    String nombreArchivo = UUID.randomUUID() + (extension.isEmpty() ? "" : "." + extension);

    try (InputStream contenido = archivo.getInputStream()) {
      Files.copy(contenido, directorio.resolve(nombreArchivo));
    } catch (IOException e) {
      throw new UncheckedIOException("No fue posible guardar la imagen " + archivo.getOriginalFilename(), e);
    }

    return new Foto(
        urlPublica + "/donaciones-service/images/" + nombreArchivo,
        detalle,
        archivo.getSize() / 1024 + " KB",
        extension,
        LocalDateTime.now());
  }

  private String obtenerExtension(String nombreArchivo) {
    if (nombreArchivo == null || !nombreArchivo.contains(".")) {
      return "";
    }
    return nombreArchivo.substring(nombreArchivo.lastIndexOf('.') + 1).toLowerCase();
  }
}
