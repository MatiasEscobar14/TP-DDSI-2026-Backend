package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.RegistroDonanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.mappers.DonanteMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.interfaces.PersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.interfaces.PersonaJuridicaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IDonanteService;
import ar.edu.utn.frba.ddsi.donaciones.utils.interfaces.IDataReader;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.io.InputStream;
import java.util.List;

import static jdk.internal.net.http.common.Log.logError;

@Service
@RequiredArgsConstructor
public class DonanteService implements IDonanteService {

  private final IDataReader dataReader;
  private final DonanteMapper mapper;
  private final PersonaHumanaRepository humanaRepository;
  private final PersonaJuridicaRepository juridicaRepository;

  @Override
  public void importarDonantes(InputStream inputStream) {

    List<RegistroDonanteDTO> registros = dataReader.leerDatos(inputStream);

    for (RegistroDonanteDTO dto : registros) {

      if (dto.isAnyNull()) {
        logError("Campos nulos", dto);
        continue;
      }

      try {
        procesarDonante(dto);
      } catch (Exception e) {
        logError(e.getMessage(), dto);
      }

    }
  }

  private void procesarDonante(RegistroDonanteDTO dto){
    if (dto.esHumana()) {
      //humanaRepository.save(mapper.toHumana(dto));
    } else if (dto.esJuridica()) {
      //juridicaRepository.save(mapper.toJuridica(dto));
    } else {
      throw new RuntimeException("Tipo de persona inválido");
    }
  }

}
