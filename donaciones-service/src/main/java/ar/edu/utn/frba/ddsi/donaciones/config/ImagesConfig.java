package ar.edu.utn.frba.ddsi.donaciones.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

/**
 * Expone las fotos de los bienes guardadas por FileStorageService.
 */
@Configuration
public class ImagesConfig implements WebMvcConfigurer {

  @Value("${donaciones.images.directorio}")
  private String directorio;

  @Override
  public void addResourceHandlers(ResourceHandlerRegistry registry) {
    // La ubicacion tiene que terminar en "/" (toUri solo la agrega si la carpeta ya existe)
    String ubicacion = Path.of(directorio).toAbsolutePath().toUri().toString();
    registry.addResourceHandler("/donaciones-service/images/**")
        .addResourceLocations(ubicacion.endsWith("/") ? ubicacion : ubicacion + "/");
  }
}
