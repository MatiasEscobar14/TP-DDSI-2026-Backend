package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import java.io.InputStream;

public interface IImportacionDonanteService {
  void importarDonantes(InputStream inputStream);
}
