package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.RegistroDonanteDTO;
import java.io.InputStream;
import java.util.List;

public interface IDonanteService {

  public void importarDonantes(InputStream inputStream);

}
