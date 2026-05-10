package ar.edu.utn.frba.ddsi.donaciones.utils.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.RegistroDonanteDTO;
import java.io.InputStream;
import java.util.List;

public interface IDataReader {
  List<RegistroDonanteDTO> leerDatos(InputStream inputStream);
}
