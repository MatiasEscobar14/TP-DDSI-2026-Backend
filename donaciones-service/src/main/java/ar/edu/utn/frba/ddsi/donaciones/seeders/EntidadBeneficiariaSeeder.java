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
    boolean primeraCarga = repo.count() == 0;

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
    guardarSiNoExiste(entidad(25L, "Entidad F2", "Buenos Aires", "CABA", "C1405", "Av. Rivadavia 4500", "-34.6195", "-58.4313", "f2-entidad@donatrack.test"));
    guardarSiNoExiste(entidad(26L, "Entidad F4", "Buenos Aires", "CABA", "C1405", "Av. Rivadavia 4500", "-34.6195", "-58.4313", "f4-entidad@donatrack.test"));
    guardarSiNoExiste(entidad(27L, "Entidad F4B", "Buenos Aires", "CABA", "C1405", "Av. Rivadavia 4500", "-34.6195", "-58.4313", "f4b-entidad@donatrack.test"));
    guardarSiNoExiste(entidad(28L, "Entidad F5", "Buenos Aires", "CABA", "C1405", "Av. Rivadavia 4500", "-34.6195", "-58.4313", "f5-entidad@donatrack.test"));
    guardarSiNoExiste(entidad(29L, "Entidad F5B", "Buenos Aires", "CABA", "C1405", "Av. Corrientes 5200", "-34.5986", "-58.4386", "f5b-entidad@donatrack.test"));
    guardarSiNoExiste(entidad(30L, "Entidad F6", "Buenos Aires", "CABA", "C1405", "Av. Rivadavia 4500", "-34.6195", "-58.4313", "f6-entidad@donatrack.test"));
    guardarSiNoExiste(entidad(31L, "Entidad F7", "Buenos Aires", "CABA", "C1405", "Av. Rivadavia 4500", "-34.6195", "-58.4313", "f7-entidad@donatrack.test"));
    guardarSiNoExiste(entidad(32L, "Entidad F8", "Buenos Aires", "CABA", "C1405", "Av. Rivadavia 4500", "-34.6195", "-58.4313", "f8-entidad@donatrack.test"));
    guardarSiNoExiste(entidad(33L, "Entidad F8B", "Buenos Aires", "CABA", "C1405", "Av. Corrientes 5200", "-34.5986", "-58.4386", "f8b-entidad@donatrack.test"));
    guardarSiNoExiste(entidad(34L, "Entidad ERROR2", "Buenos Aires", "CABA", "C1405", "Av. Rivadavia 4500", "-34.6195", "-58.4313", "error2-entidad@donatrack.test"));
    guardarSiNoExiste(entidad(35L, "Entidad ERROR3", "Buenos Aires", "CABA", "C1405", "Av. Rivadavia 4500", "-34.6195", "-58.4313", "error3-entidad@donatrack.test"));
    guardarSiNoExiste(entidad(36L, "Entidad RESILIENCIA", "Buenos Aires", "CABA", "C1405", "Av. Rivadavia 4500", "-34.6195", "-58.4313", "resiliencia-entidad@donatrack.test"));
    if (primeraCarga) {
      for (long usuario = 6; usuario <= 11; usuario++) verificar(usuario, usuario - 5);
      verificar(25L, 7L);
      verificar(26L, 8L);
      verificar(27L, 9L);
      verificar(28L, 10L);
      verificar(29L, 11L);
      verificar(30L, 12L);
      verificar(31L, 13L);
      verificar(32L, 14L);
      verificar(33L, 15L);
      verificar(34L, 16L);
      verificar(35L, 17L);
      verificar(36L, 18L);
    }

  }

  private void guardarSiNoExiste(EntidadBeneficiaria entidad) {
    if (!repo.existsByRazonSocial(entidad.getRazonSocial())) {
      repo.saveAndFlush(entidad);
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

  private void verificar(long usuario, long esperado) {
    var entidad = repo.findByUsuarioId(usuario).stream().findFirst().orElseThrow();
    if (!Long.valueOf(esperado).equals(entidad.getId()))
      throw new IllegalStateException("ID de entidad inesperado: " + usuario);
  }
}
