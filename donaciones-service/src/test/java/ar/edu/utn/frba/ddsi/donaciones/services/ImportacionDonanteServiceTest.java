package ar.edu.utn.frba.ddsi.donaciones.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import ar.edu.utn.frba.ddsi.donaciones.clients.autenticacion.IAutenticacionClient;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.RegistroDonanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.autenticacion.RegistroUsuarioClientDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.autenticacion.UsuarioRegistradoDTO;
import ar.edu.utn.frba.ddsi.donaciones.events.DonacionesEventPublisher;
import ar.edu.utn.frba.ddsi.donaciones.mappers.IDonanteMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaJuridicaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.impl.ImportacionDonanteService;
import ar.edu.utn.frba.ddsi.donaciones.utils.interfaces.IDataReader;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class ImportacionDonanteServiceTest {

  @Mock
  private IDataReader dataReader;

  @Mock
  private IPersonaHumanaRepository humanaRepository;

  @Mock
  private IPersonaJuridicaRepository juridicaRepository;

  @Mock
  private IDonanteMapper mapper;

  @Mock
  private IAutenticacionClient autenticacionClient;

  @Mock
  private DonacionesEventPublisher donacionesEventPublisher;

  @InjectMocks
  private ImportacionDonanteService service;

  @Test
  @DisplayName("Importar correctamente donante humano")
  void importarDonanteHumano() {

    RegistroDonanteDTO dto = dtoHumanoValido();
    PersonaHumana humana = new PersonaHumana("Juan Perez", null, "123");
    UsuarioRegistradoDTO usuarioRegistrado = new UsuarioRegistradoDTO(10L, "juan@mail.com", "DONANTE_HUMANO");

    when(dataReader.leerDatos(any())).thenReturn(List.of(dto));
    when(humanaRepository.findByNroDocumento("12345678")).thenReturn(Optional.empty());
    when(mapper.toHumana(dto)).thenReturn(humana);
    when(autenticacionClient.registrarUsuario(any(RegistroUsuarioClientDTO.class))).thenReturn(usuarioRegistrado);

    service.importarDonantes(new ByteArrayInputStream(new byte[0]));

    assertEquals(10L, humana.getUsuarioId());
    verify(humanaRepository).save(humana);
    verify(donacionesEventPublisher).publicarBienvenidaDonante(
        eq("Juan Perez"),
        any(),
        eq(10L),
        eq("juan@mail.com"),
        eq("asd123")
    );
    verify(juridicaRepository, never()).save(any());
  }

  @Test
  @DisplayName("Importar correctamente donante jurídico")
  void importarDonanteJuridico() {

    RegistroDonanteDTO dto = dtoJuridicoValido();
    PersonaJuridica juridica = new PersonaJuridica("Empresa", null, "123");
    UsuarioRegistradoDTO usuarioRegistrado = new UsuarioRegistradoDTO(20L, "empresa@mail.com", "DONANTE_JURIDICO");

    when(dataReader.leerDatos(any())).thenReturn(List.of(dto));
    when(juridicaRepository.findByNroDocumento("30233456789")).thenReturn(Optional.empty());
    when(mapper.toJuridica(dto)).thenReturn(juridica);
    when(autenticacionClient.registrarUsuario(any(RegistroUsuarioClientDTO.class))).thenReturn(usuarioRegistrado);

    service.importarDonantes(new ByteArrayInputStream(new byte[0]));

    assertEquals(20L, juridica.getUsuarioId());
    verify(juridicaRepository).save(juridica);
    verify(donacionesEventPublisher).publicarBienvenidaDonante(
        eq("Empresa"),
        any(),
        eq(20L),
        eq("empresa@mail.com"),
        eq("asd123")
    );
    verify(humanaRepository, never()).save(any());
  }

  @Test
  @DisplayName("Actualizar donante humano existente sin volver a registrar usuario ni enviar bienvenida")
  void actualizarDonanteHumanoExistente() {

    RegistroDonanteDTO dto = dtoHumanoValido();
    PersonaHumana personaExistente = new PersonaHumana("Nombre Anterior", null, "12345678");
    personaExistente.setUsuarioId(55L);

    when(dataReader.leerDatos(any())).thenReturn(List.of(dto));
    when(humanaRepository.findByNroDocumento("12345678")).thenReturn(Optional.of(personaExistente));

    service.importarDonantes(new ByteArrayInputStream(new byte[0]));

    assertEquals("Juan Perez", personaExistente.getNombre());
    assertEquals(55L, personaExistente.getUsuarioId());
    verify(humanaRepository).save(personaExistente);
    verify(autenticacionClient, never()).registrarUsuario(any());
    verify(donacionesEventPublisher, never()).publicarBienvenidaDonante(any(), any(), any(), any(), any());
  }

  @Test
  @DisplayName("Importar múltiples donantess de distinto tipo")
  void importarMultiplesDonantes() {

    RegistroDonanteDTO humano = dtoHumanoValido();
    RegistroDonanteDTO juridico = dtoJuridicoValido();

    when(dataReader.leerDatos(any())).thenReturn(List.of(humano, juridico));
    when(humanaRepository.findByNroDocumento(any())).thenReturn(Optional.empty());
    when(juridicaRepository.findByNroDocumento(any())).thenReturn(Optional.empty());
    when(mapper.toHumana(humano)).thenReturn(new PersonaHumana("Juan", null, "1"));
    when(mapper.toJuridica(juridico)).thenReturn(new PersonaJuridica("Empresa", null, "2"));
    when(autenticacionClient.registrarUsuario(any(RegistroUsuarioClientDTO.class)))
        .thenReturn(new UsuarioRegistradoDTO(1L, "juan@mail.com", "DONANTE_HUMANO"))
        .thenReturn(new UsuarioRegistradoDTO(2L, "empresa@mail.com", "DONANTE_JURIDICO"));

    service.importarDonantes(new ByteArrayInputStream(new byte[0]));

    verify(humanaRepository, times(1)).save(any());
    verify(juridicaRepository, times(1)).save(any());
  }

  @Test
  @DisplayName("No guarda donante con campos nulos")
  void noGuardaSiCamposNulos() {

    RegistroDonanteDTO dto = new RegistroDonanteDTO();

    when(dataReader.leerDatos(any())).thenReturn(List.of(dto));

    service.importarDonantes(new ByteArrayInputStream(new byte[0]));

    verify(humanaRepository, never()).save(any());
    verify(juridicaRepository, never()).save(any());
  }

  @Test
  @DisplayName("Lista vacía de donantes no genera operaciones")
  void listaVaciaNoHaceNada() {

    when(dataReader.leerDatos(any())).thenReturn(List.of());

    service.importarDonantes(new ByteArrayInputStream(new byte[0]));

    verifyNoInteractions(humanaRepository, juridicaRepository);
  }

  @Test
  @DisplayName("Falla mapeo de un donante, continúa con otros registros")
  void mapperFallaContinuaProcesando() {

    RegistroDonanteDTO dto1 = dtoHumanoValido();

    RegistroDonanteDTO dto2 = new RegistroDonanteDTO();
    dto2.setTipoPersona("HUMANA");
    dto2.setTipoDocumento("DNI");
    dto2.setDocumento("456");
    dto2.setNombreORazonSocial("Pedro");
    dto2.setEmail("b@b.com");
    dto2.setTelefono("456");

    when(dataReader.leerDatos(any())).thenReturn(List.of(dto1, dto2));
    when(humanaRepository.findByNroDocumento(any())).thenReturn(Optional.empty());
    when(mapper.toHumana(any(RegistroDonanteDTO.class)))
        .thenThrow(new RuntimeException("error"))
        .thenReturn(new PersonaHumana("Pedro", null, "456"));
    when(autenticacionClient.registrarUsuario(any(RegistroUsuarioClientDTO.class)))
        .thenReturn(new UsuarioRegistradoDTO(30L, "b@b.com", "DONANTE_HUMANO"));

    service.importarDonantes(new ByteArrayInputStream(new byte[0]));

    verify(humanaRepository, times(1)).save(any());
  }

  @Test
  @DisplayName("Tipo de persona inválido no corta el flujo")
  void tipoInvalidoSigueProceso() {

    RegistroDonanteDTO invalido = dtoBase();
    invalido.setTipoPersona("ALIEN");

    RegistroDonanteDTO valido = dtoHumanoValido();

    when(dataReader.leerDatos(any())).thenReturn(List.of(invalido, valido));
    when(humanaRepository.findByNroDocumento(any())).thenReturn(Optional.empty());
    when(mapper.toHumana(valido)).thenReturn(new PersonaHumana("OK", null, "1"));
    when(autenticacionClient.registrarUsuario(any(RegistroUsuarioClientDTO.class)))
        .thenReturn(new UsuarioRegistradoDTO(40L, "juan@mail.com", "DONANTE_HUMANO"));

    service.importarDonantes(new ByteArrayInputStream(new byte[0]));

    verify(humanaRepository, times(1)).save(any());
  }


  // DTO HELPERS

  private RegistroDonanteDTO dtoHumanoValido() {
    RegistroDonanteDTO dto = dtoBase();
    dto.setTipoPersona("HUMANA");
    dto.setTipoDocumento("DNI");
    dto.setDocumento("12345678");
    dto.setNombreORazonSocial("Juan Perez");
    dto.setEmail("juan@mail.com");
    dto.setTelefono("1123456789");
    return dto;
  }

  private RegistroDonanteDTO dtoJuridicoValido() {
    RegistroDonanteDTO dto = dtoBase();
    dto.setTipoPersona("JURIDICA");
    dto.setTipoDocumento("CUIT");
    dto.setDocumento("30233456789");
    dto.setNombreORazonSocial("Empresa SRL");
    dto.setEmail("empresa@mail.com");
    dto.setTelefono("1199999999");
    return dto;
  }

  private RegistroDonanteDTO dtoBase() {
    return new RegistroDonanteDTO();
  }
}
