package ar.edu.utn.frba.ddsi.donaciones.utils.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.RegistroDonanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.utils.interfaces.IDataReader;
import org.apache.commons.csv.*;
import org.apache.commons.io.input.BOMInputStream;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

@Component
public class CSVReader implements IDataReader {

  @Override
  public List<RegistroDonanteDTO> leerDatos(InputStream inputStream) {

    if (inputStream == null) {
      throw new RuntimeException("InputStream nulo");
    }

    List<RegistroDonanteDTO> registros = new ArrayList<>();

    try (InputStream bomInputStream = BOMInputStream.builder()
        .setInputStream(inputStream)
        .get();
         Reader reader = new InputStreamReader(bomInputStream);
         CSVParser csvParser = new CSVParser(
             reader,
             CSVFormat.DEFAULT
                 .builder()
                 .setHeader()
                 .setSkipHeaderRecord(true)
                 .setIgnoreHeaderCase(true)
                 .setTrim(true)
                 .build()
         )) {

      for (CSVRecord record : csvParser) {

        RegistroDonanteDTO dto = new RegistroDonanteDTO();

        dto.setTipoPersona(record.get("TipoPersona"));
        dto.setTipoDocumento(record.get("TipoDoc"));
        dto.setDocumento(record.get("Documento"));
        dto.setNombreORazonSocial(record.get("Nombre/Razón Social"));
        dto.setEmail(record.get("Email"));
        dto.setTelefono(record.get("Teléfono"));

        registros.add(dto);
      }

    } catch (Exception e) {
      throw new RuntimeException("Error al parsear CSV", e);
    }

    return registros;
  }
}