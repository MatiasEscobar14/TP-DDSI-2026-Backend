package ar.edu.utn.frba.ddsi.donaciones.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.RegistroDonanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.utils.impl.CSVReader;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.io.InputStream;
import java.util.List;

public class CSVReaderTest {

  @Test
  @DisplayName("Leer registros de archivo CSV")
  public void leerArchivoCorrectamente(){
    CSVReader reader = new CSVReader();

    InputStream inputStream = getClass()
        .getClassLoader()
        .getResourceAsStream("archivos/donantes.csv");

    List<RegistroDonanteDTO> resultados = reader.leerDatos(inputStream);

    assertEquals(20000, resultados.size());

    RegistroDonanteDTO primero = resultados.get(0);

    assertEquals("HUMANA", primero.getTipoPersona());
    assertEquals("Ana Navarro", primero.getNombreORazonSocial());
    assertEquals("ananavarro3658@yahoo.com", primero.getEmail());
  }

  @Test
  @DisplayName("Leer de archivo que no encuentra")
  void leerArchivoNoExiste() {

    CSVReader reader = new CSVReader();

    InputStream inputStream = getClass()
        .getClassLoader()
        .getResourceAsStream("archivos/no_existe.csv");

    assertNull(inputStream);

    RuntimeException exception = assertThrows(
        RuntimeException.class,
        () -> reader.leerDatos(inputStream)
    );

    assertTrue(exception.getMessage().contains("InputStream nulo"));
  }

}
