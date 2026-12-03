package ar.edu.utn.frba.ddsi.donaciones.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import ar.edu.utn.frba.ddsi.donaciones.clients.autenticacion.IAutenticacionClient;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.RegistroDonanteDTO;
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
    PersonaHumana humana = new PersonaHumana("Juan Perez", null, "12345678");
    UsuarioRegistradoDTO usuarioRegistrado = new UsuarioRegistradoDTO(10L, "juan@mail.com", "DONANTE_HUMANO");

    when(dataReader.leerDatos(any())).thenReturn(List.of(dto));
    when(humanaRepository.findByNroDocumentoIn(anyCollection())).thenReturn(List.of());
    when(mapper.toHumana(dto)).thenReturn(humana);
    when(autenticacionClient.registrarUsuariosMasivo(anyList())).thenReturn(List.of(usuarioRegistrado));

    service.importarDonantes(new ByteArrayInputStream(new byte[0]));

    assertEquals(10L, humana.getUsuarioId());
    verify(humanaRepository).saveAllAndFlush(List.of(humana));
    verify(donacionesEventPublisher).publicarBienvenidaDonante(
        eq("Juan Perez"),
        any(),
        eq(10L),
        eq("juan@mail.com"),
        eq("asd123")
    );
    verify(juridicaRepository, never()).saveAllAndFlush(anyList());
  }

  @Test
  @DisplayName("Importar correctamente donante jurídico")
  void importarDonanteJuridico() {

    RegistroDonanteDTO dto = dtoJuridicoValido();
    PersonaJuridica juridica = new PersonaJuridica("Empresa", null, "30233456789");
    UsuarioRegistradoDTO usuarioRegistrado = new UsuarioRegistradoDTO(20L, "empresa@mail.com", "DONANTE_JURIDICO");

    when(dataReader.leerDatos(any())).thenReturn(List.of(dto));
    when(juridicaRepository.findByNroDocumentoIn(anyCollection())).thenReturn(List.of());
    when(mapper.toJuridica(dto)).thenReturn(juridica);
    when(autenticacionClient.registrarUsuariosMasivo(anyList())).thenReturn(List.of(usuarioRegistrado));

    service.importarDonantes(new ByteArrayInputStream(new byte[0]));

    assertEquals(20L, juridica.getUsuarioId());
    verify(juridicaRepository).saveAllAndFlush(List.of(juridica));
    verify(donacionesEventPublisher).publicarBienvenidaDonante(
        eq("Empresa"),
        any(),
        eq(20L),
        eq("empresa@mail.com"),
        eq("asd123")
    );
    verify(humanaRepository, never()).saveAllAndFlush(anyList());
  }

  @Test
  @DisplayName("Actualizar donante humano existente sin volver a registrar usuario ni enviar bienvenida")
  void actualizarDonanteHumanoExistente() {

    RegistroDonanteDTO dto = dtoHumanoValido();
    PersonaHumana personaExistente = new PersonaHumana("Nombre Anterior", null, "12345678");
    personaExistente.setApellido("Apellido Viejo");
    personaExistente.setUsuarioId(55L);

    when(dataReader.leerDatos(any())).thenReturn(List.of(dto));
    when(humanaRepository.findByNroDocumentoIn(anyCollection())).thenReturn(List.of(personaExistente));

    service.importarDonantes(new ByteArrayInputStream(new byte[0]));

    assertEquals("Juan Perez", personaExistente.getNombre());
    assertNull(personaExistente.getApellido());
    assertEquals(55L, personaExistente.getUsuarioId());
    verify(humanaRepository).saveAllAndFlush(List.of(personaExistente));
    verify(autenticacionClient, never()).registrarUsuariosMasivo(anyList());
    verify(donacionesEventPublisher, never()).publicarBienvenidaDonante(any(), any(), any(), any(), any());
  }

  @Test
  @DisplayName("Importar múltiples donantes de distinto tipo en un solo llamado masivo a auth")
  void importarMultiplesDonantes() {

    RegistroDonanteDTO humano = dtoHumanoValido();
    RegistroDonanteDTO juridico = dtoJuridicoValido();

    when(dataReader.leerDatos(any())).thenReturn(List.of(humano, juridico));
    when(humanaRepository.findByNroDocumentoIn(anyCollection())).thenReturn(List.of());
    when(juridicaRepository.findByNroDocumentoIn(anyCollection())).thenReturn(List.of());
    when(mapper.toHumana(humano)).thenReturn(new PersonaHumana("Juan", null, "12345678"));
    when(mapper.toJuridica(juridico)).thenReturn(new PersonaJuridica("Empresa", null, "30233456789"));
    when(autenticacionClient.registrarUsuariosMasivo(anyList()))
        .thenReturn(List.of(
            new UsuarioRegistradoDTO(1L, "juan@mail.com", "DONANTE_HUMANO"),
            new UsuarioRegistradoDTO(2L, "empresa@mail.com", "DONANTE_JURIDICO")
        ));

    service.importarDonantes(new ByteArrayInputStream(new byte[0]));

    verify(autenticacionClient, times(1)).registrarUsuariosMasivo(anyList());
    verify(humanaRepository, times(1)).saveAllAndFlush(anyList());
    verify(juridicaRepository, times(1)).saveAllAndFlush(anyList());
  }

  @Test
  @DisplayName("Omite correos duplicados en el mismo lote sin fallar el resto")
  void omiteCorreosDuplicadosEnLote() {
    RegistroDonanteDTO dto1 = dtoHumanoValido();
    RegistroDonanteDTO dto2 = dtoHumanoValido();
    dto2.setDocumento("99999999");

    PersonaHumana humana1 = new PersonaHumana("Juan Perez", null, "12345678");

    when(dataReader.leerDatos(any())).thenReturn(List.of(dto1, dto2));
    when(humanaRepository.findByNroDocumentoIn(anyCollection())).thenReturn(List.of());
    when(mapper.toHumana(dto1)).thenReturn(humana1);
    when(autenticacionClient.registrarUsuariosMasivo(anyList()))
        .thenReturn(List.of(new UsuarioRegistradoDTO(10L, "juan@mail.com", "DONANTE_HUMANO")));

    service.importarDonantes(new ByteArrayInputStream(new byte[0]));

    verify(humanaRepository).saveAllAndFlush(List.of(humana1));
    verify(donacionesEventPublisher, times(1)).publicarBienvenidaDonante(any(), any(), eq(10L), eq("juan@mail.com"), eq("asd123"));
  }

  @Test
  @DisplayName("No guarda donante con campos nulos")
  void noGuardaSiCamposNulos() {

    RegistroDonanteDTO dto = new RegistroDonanteDTO();

    when(dataReader.leerDatos(any())).thenReturn(List.of(dto));

    service.importarDonantes(new ByteArrayInputStream(new byte[0]));

    verify(humanaRepository, never()).saveAllAndFlush(anyList());
    verify(juridicaRepository, never()).saveAllAndFlush(anyList());
  }

  @Test
  @DisplayName("Lista vacía de donantes no genera operaciones")
  void listaVaciaNoHaceNada() {

    when(dataReader.leerDatos(any())).thenReturn(List.of());

    service.importarDonantes(new ByteArrayInputStream(new byte[0]));

    verifyNoInteractions(humanaRepository, juridicaRepository, autenticacionClient);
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
    dto2.setTelefono("1123456789");

    PersonaHumana pedro = new PersonaHumana("Pedro", null, "456");

    when(dataReader.leerDatos(any())).thenReturn(List.of(dto1, dto2));
    when(humanaRepository.findByNroDocumentoIn(anyCollection())).thenReturn(List.of());
    when(mapper.toHumana(dto1)).thenThrow(new RuntimeException("error"));
    when(mapper.toHumana(dto2)).thenReturn(pedro);
    when(autenticacionClient.registrarUsuariosMasivo(anyList()))
        .thenReturn(List.of(new UsuarioRegistradoDTO(30L, "b@b.com", "DONANTE_HUMANO")));

    service.importarDonantes(new ByteArrayInputStream(new byte[0]));

    verify(humanaRepository, times(1)).saveAllAndFlush(List.of(pedro));
  }

  @Test
  @DisplayName("Tipo de persona inválido no corta el flujo")
  void tipoInvalidoSigueProceso() {

    RegistroDonanteDTO invalido = dtoBase();
    invalido.setTipoPersona("ALIEN");
    invalido.setTipoDocumento("DNI");
    invalido.setDocumento("111");
    invalido.setNombreORazonSocial("ET");
    invalido.setEmail("et@mail.com");
    invalido.setTelefono("1123456789");

    RegistroDonanteDTO valido = dtoHumanoValido();
    PersonaHumana ok = new PersonaHumana("OK", null, "12345678");

    when(dataReader.leerDatos(any())).thenReturn(List.of(invalido, valido));
    when(humanaRepository.findByNroDocumentoIn(anyCollection())).thenReturn(List.of());
    when(mapper.toHumana(valido)).thenReturn(ok);
    when(autenticacionClient.registrarUsuariosMasivo(anyList()))
        .thenReturn(List.of(new UsuarioRegistradoDTO(40L, "juan@mail.com", "DONANTE_HUMANO")));

    service.importarDonantes(new ByteArrayInputStream(new byte[0]));

    verify(humanaRepository, times(1)).saveAllAndFlush(List.of(ok));
  }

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
