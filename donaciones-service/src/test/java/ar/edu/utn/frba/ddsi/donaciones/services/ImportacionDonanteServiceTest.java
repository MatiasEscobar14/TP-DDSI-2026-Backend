package ar.edu.utn.frba.ddsi.donaciones.services;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.RegistroDonanteDTO;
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

  @InjectMocks
  private ImportacionDonanteService service;

  @Test
  @DisplayName("Importar correctamente donante humano")
  void importarDonanteHumano() {

    RegistroDonanteDTO dto = dtoHumanoValido();
    PersonaHumana humana = new PersonaHumana("Juan Perez", null, "123");

    when(dataReader.leerDatos(any())).thenReturn(List.of(dto));
    when(mapper.toHumana(dto)).thenReturn(humana);

    service.importarDonantes(new ByteArrayInputStream(new byte[0]));

    verify(humanaRepository).save(humana);
    verify(juridicaRepository, never()).save(any());
  }

  @Test
  @DisplayName("Importar correctamente donante jurídico")
  void importarDonanteJuridico() {

    RegistroDonanteDTO dto = dtoJuridicoValido();
    PersonaJuridica juridica = new PersonaJuridica("Empresa", null, "123");

    when(dataReader.leerDatos(any())).thenReturn(List.of(dto));
    when(mapper.toJuridica(dto)).thenReturn(juridica);

    service.importarDonantes(new ByteArrayInputStream(new byte[0]));

    verify(juridicaRepository).save(juridica);
    verify(humanaRepository, never()).save(any());
  }

  @Test
  @DisplayName("Importar múltiples donantess de distinto tipo")
  void importarMultiplesDonantes() {

    RegistroDonanteDTO humano = dtoHumanoValido();
    RegistroDonanteDTO juridico = dtoJuridicoValido();

    when(dataReader.leerDatos(any())).thenReturn(List.of(humano, juridico));

    when(mapper.toHumana(humano)).thenReturn(new PersonaHumana("Juan", null, "1"));
    when(mapper.toJuridica(juridico)).thenReturn(new PersonaJuridica("Empresa", null, "2"));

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

    when(mapper.toHumana(any(RegistroDonanteDTO.class)))
        .thenThrow(new RuntimeException("error"))
        .thenReturn(new PersonaHumana("Pedro", null, "456"));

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
    when(mapper.toHumana(valido)).thenReturn(new PersonaHumana("OK", null, "1"));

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