package ar.edu.utn.frba.ddsi.donaciones.utils.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.RegistroDonanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.utils.interfaces.IDataReader;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.io.input.BOMInputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Component
public class CSVReader implements IDataReader {

  private static final Logger registroEventos = LoggerFactory.getLogger(CSVReader.class);

  @Override
  public List<RegistroDonanteDTO> leerDatos(InputStream flujoEntrada) {

    if (flujoEntrada == null) {
      throw new RuntimeException("InputStream nulo");
    }

    List<RegistroDonanteDTO> registros = new ArrayList<>();

    try (InputStream flujoSinBom = BOMInputStream.builder()
        .setInputStream(flujoEntrada)
        .get();
         Reader lector = new InputStreamReader(flujoSinBom, StandardCharsets.UTF_8);
         CSVParser analizadorCsv = new CSVParser(
             lector,
             CSVFormat.DEFAULT
                 .builder()
                 .setHeader()
                 .setSkipHeaderRecord(true)
                 .setIgnoreHeaderCase(true)
                 .setTrim(true)
                 .build()
         )) {

      for (CSVRecord filaCsv : analizadorCsv) {
        try {
          RegistroDonanteDTO registroDonante = new RegistroDonanteDTO();

          registroDonante.setTipoPersona(filaCsv.get("TipoPersona"));
          registroDonante.setTipoDocumento(filaCsv.get("TipoDoc"));
          registroDonante.setDocumento(filaCsv.get("Documento"));
          registroDonante.setNombreORazonSocial(filaCsv.get("Nombre/Razón Social"));
          registroDonante.setEmail(filaCsv.get("Email"));
          registroDonante.setTelefono(filaCsv.get("Teléfono"));

          registros.add(registroDonante);
        } catch (IllegalArgumentException filaInvalida) {
          registroEventos.warn("Fila CSV {} ignorada por formato inválido: {}", filaCsv.getRecordNumber(), filaInvalida.getMessage());
        }
      }

    } catch (Exception excepcionLectura) {
      throw new RuntimeException("Error al parsear CSV", excepcionLectura);
    }

    return registros;
  }
}
