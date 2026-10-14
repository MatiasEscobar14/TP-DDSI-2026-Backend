package ar.edu.utn.frba.ddsi.donaciones.mappers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.ContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.UbicacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.entidadBeneficiaria.EntidadCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.EntidadDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoContacto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import java.time.LocalDateTime;
import java.util.List;

@SpringBootTest
@ActiveProfiles("test")
public class EntidadBeneficiariaMapperTest {

  @Autowired
  private IEntidadBeneficiariaMapper mapper;

  @Autowired
  private IContactoMapper contactoMapper;

  @Autowired
  private IUbicacionMapper ubicacionMapper;

  @Test
  @DisplayName("Mapear dto a EntidadBeneficiaria")
  void dtoToEntidad() {

    EntidadCreateDTO dto = createDTO();

    EntidadBeneficiaria entidad = mapper.toEntidadBeneficiaria(dto);

    assertEquals("Comedor Los Pibes", entidad.getRazonSocial());

    assertNotNull(entidad.getUbicacion());

    assertEquals(2, entidad.getContactosRepresentantes().size());
    assertNull(entidad.getUsuarioId());
  }

  @Test
  @DisplayName("Mapear EntidadBeneficiaria a dto")
  void entidadToDTO() {

    EntidadBeneficiaria entidad = entidad();

    EntidadDTO dto = mapper.toDTO(entidad);

    assertEquals(entidad.getRazonSocial(), dto.razonSocial());

    assertEquals(entidad.getContactosRepresentantes().size(), dto.contactosRepresentantes().size());

    assertNotNull(dto.ubicacion());
  }

  @Test
  @DisplayName("Mapear necesidades pendientes y completadas")
  void mapearContadoresNecesidades() {

    EntidadBeneficiaria entidad = entidad();

    Necesidad completada = new Necesidad();

    completada.setCompletada(true);

    Necesidad pendiente1 = new Necesidad();

    pendiente1.setCompletada(false);

    Necesidad pendiente2 = new Necesidad();

    pendiente2.setCompletada(false);

    entidad.setNecesidades(
        List.of(
            completada,
            pendiente1,
            pendiente2
        )
    );

    EntidadDTO dto = mapper.toDTO(entidad);

    assertEquals(1, dto.necesidadesCompletadas());

    assertEquals(2, dto.necesidadesPendientes());
  }

  // HELPERS

  private EntidadCreateDTO createDTO() {

    return new EntidadCreateDTO(
        "Comedor Los Pibes",
        ubicacionDTO(),
        contactos()
    );
  }

  private EntidadBeneficiaria entidad() {

    EntidadBeneficiaria entidad = new EntidadBeneficiaria();

    entidad.setId(1L);

    entidad.setRazonSocial(
        "Comedor Los Pibes"
    );

    entidad.setUbicacion(ubicacionMapper.toUbicacion(ubicacionDTO()));

    entidad.setContactosRepresentantes(
        contactos()
            .stream()
            .map(contactoMapper::toContacto)
            .toList()
    );

    entidad.setFechaCreacion(LocalDateTime.now());

    entidad.setFechaUltimaModificacion(LocalDateTime.now());

    return entidad;
  }

  private UbicacionDTO ubicacionDTO() {

    return new UbicacionDTO(
        "Argentina",
        "Buenos Aires",
        "CABA",
        "1000",
        "Av Siempre Viva 123",
        null,
        null
    );
  }

  private List<ContactoDTO> contactos() {

    return List.of(
        new ContactoDTO(
            "mail@test.com",
            TipoContacto.CORREO,
            true
        ),
        new ContactoDTO(
            "1122334455",
            TipoContacto.WHATSAPP,
            false
        )
    );
  }
}
