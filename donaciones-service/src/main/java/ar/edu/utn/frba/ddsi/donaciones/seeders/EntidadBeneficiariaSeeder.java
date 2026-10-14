package ar.edu.utn.frba.ddsi.donaciones.seeders;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Ubicacion;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoContacto;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IEntidadBeneficiariaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidades repartidas en distintas provincias para que el mapa de donaciones entregadas tenga marcadores.
 * Se crean por nombre (y no solo si la tabla esta vacia) para no chocar con entidades cargadas a mano.
 */
@Component
@RequiredArgsConstructor
public class EntidadBeneficiariaSeeder {

  private final IEntidadBeneficiariaRepository repo;

  public void seed() {

    guardarSiNoExiste(entidad(UsuariosSeeder.COMEDOR_LOS_PIBES, "Comedor Los Pibes", "Buenos Aires", "CABA", "C1160", "Olavarría 486",
        "-34.6345", "-58.3631", "comedorlospibes@gmail.com"));
    guardarSiNoExiste(entidad(UsuariosSeeder.ESCUELA_RURAL_12, "Escuela Rural N° 12", "Buenos Aires", "Cañuelas", "B1814", "Ruta 3 km 62",
        "-35.0517", "-58.7607", "escuelarural12@abc.gob.ar"));
    guardarSiNoExiste(entidad(UsuariosSeeder.CENTRO_COMUNITARIO_GUEMES, "Centro Comunitario Barrio Güemes", "Córdoba", "Córdoba", "X5000", "Belgrano 820",
        "-31.4201", "-64.1888", "ccguemes@gmail.com"));
    guardarSiNoExiste(entidad(UsuariosSeeder.MERENDERO_MANOS_UNIDAS, "Merendero Manos Unidas", "Santa Fe", "Rosario", "S2000", "Av. Pellegrini 1500",
        "-32.9468", "-60.6393", "manosunidas.rosario@gmail.com"));
    guardarSiNoExiste(entidad(UsuariosSeeder.HOGAR_DEL_VALLE, "Hogar Nuestra Señora del Valle", "Mendoza", "Mendoza", "M5500", "San Martín 1200",
        "-32.8895", "-68.8458", "hogardelvalle@gmail.com"));
    guardarSiNoExiste(entidad(UsuariosSeeder.RED_SOLIDARIA_NORTE, "Red Solidaria del Norte", "Tucumán", "San Miguel de Tucumán", "T4000", "24 de Septiembre 300",
        "-26.8083", "-65.2176", "redsolidarianorte@gmail.com"));
  }

  private void guardarSiNoExiste(EntidadBeneficiaria entidad) {
    if (!repo.existsByRazonSocial(entidad.getRazonSocial())) {
      repo.save(entidad);
    }
  }

  private EntidadBeneficiaria entidad(long usuarioId, String razonSocial, String provincia, String ciudad, String codigoPostal,
                                      String direccion, String latitud, String longitud, String correo) {
    LocalDateTime ahora = LocalDateTime.now();

    EntidadBeneficiaria entidad = new EntidadBeneficiaria();
    entidad.setUsuarioId(usuarioId);
    entidad.setRazonSocial(razonSocial);
    entidad.setUbicacion(new Ubicacion("Argentina", provincia, ciudad, codigoPostal, direccion, latitud, longitud));
    entidad.setContactosRepresentantes(new ArrayList<>(List.of(new Contacto(correo, TipoContacto.CORREO, true))));
    entidad.setFechaCreacion(ahora);
    entidad.setFechaUltimaModificacion(ahora);
    return entidad;
  }
}
