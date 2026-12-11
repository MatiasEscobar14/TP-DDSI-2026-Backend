package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Foto;
import ar.edu.utn.frba.ddsi.logistica.services.interfaces.IFileStorageService;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class FileStorageService implements IFileStorageService {

  private final Path storageLocation = Path.of("uploads"); // CARPETA LOCAL
  // Las recepciones del seeder apuntan a imágenes que vienen dentro del jar (resources/demo)
  private static final String PREFIJO_DEMO = "/demo/";

  public FileStorageService() throws IOException {
    if (!Files.exists(storageLocation)) {
      Files.createDirectories(storageLocation);
    }
  }

  @Override
  public List<Foto> guardarFotos(List<MultipartFile> archivos) {
    List<Foto> fotos = new ArrayList<>();

    for (MultipartFile archivo : archivos) {

      validar(archivo);

      String extension = obtenerExtension(archivo.getOriginalFilename());

      String nombreArchivo = System.currentTimeMillis() + "_" + archivo.getOriginalFilename();

      Path destino = storageLocation.resolve(nombreArchivo);

      try {
        Files.copy(archivo.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);
      } catch (IOException e) {
        throw new RuntimeException("No fue posible guardar la imagen " + archivo.getOriginalFilename(), e);
      }

      Foto foto = new Foto();

      foto.setPath(destino.toString());
      foto.setDescripcion(archivo.getOriginalFilename());
      foto.setExtension(extension);
      foto.setTamanio(archivo.getSize() / 1024 + " KB");
      foto.setFechaDeCarga(LocalDateTime.now());

      fotos.add(foto);
    }

    return fotos;
  }

  // El path guardado es relativo a la carpeta de trabajo; se rechaza cualquiera que salga de uploads
  @Override
  public Resource cargarFoto(Foto foto) {
    if (foto.getPath() != null && foto.getPath().startsWith(PREFIJO_DEMO)) {
      return cargarFotoDemo(foto);
    }
    Path carpeta = storageLocation.toAbsolutePath().normalize();
    Path archivo = Path.of(foto.getPath()).toAbsolutePath().normalize();
    if (!archivo.startsWith(carpeta) || !Files.isReadable(archivo)) {
      throw new ResourceNotFoundException("No se encontró la foto " + foto.getDescripcion());
    }
    return new FileSystemResource(archivo);
  }

  // Solo el nombre del archivo: no se puede salir de resources/demo
  private Resource cargarFotoDemo(Foto foto) {
    Path nombre = Path.of(foto.getPath()).getFileName();
    Resource recurso = nombre != null ? new ClassPathResource("demo/" + nombre) : null;
    if (recurso == null || !recurso.exists()) {
      throw new ResourceNotFoundException("No se encontró la foto " + foto.getDescripcion());
    }
    return recurso;
  }

  private void validar(MultipartFile archivo) {

    if (archivo == null || archivo.isEmpty()) {
      throw new IllegalArgumentException("El archivo está vacío");
    }

    String tipo = archivo.getContentType();

    if (tipo == null || !tipo.startsWith("image")) {
      throw new IllegalArgumentException("Solo se permiten imágenes");
    }

    if (archivo.getSize() > 5 * 1024 * 1024) {
      throw new IllegalArgumentException("La imagen supera los 5MB");
    }
  }

  private String obtenerExtension(String nombreArchivo) {

    if (nombreArchivo == null || !nombreArchivo.contains(".")) {
      return "";
    }

    return nombreArchivo.substring(nombreArchivo.lastIndexOf('.') + 1);

  }

}
