package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.RegistroDonanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.mappers.IDonanteImportMapper;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaJuridicaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IDonanteService;
import ar.edu.utn.frba.ddsi.donaciones.utils.interfaces.IDataReader;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.io.InputStream;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DonanteService implements IDonanteService {

  private static final Logger log = LoggerFactory.getLogger(DonanteService.class);
  private final IDonanteImportMapper mapper;
  private final IDataReader dataReader;
  private final IPersonaHumanaRepository humanaRepository;
  private final IPersonaJuridicaRepository juridicaRepository;

  @Override
  public void importarDonantes(InputStream inputStream) {

    List<RegistroDonanteDTO> registros = dataReader.leerDatos(inputStream);

    for (RegistroDonanteDTO dto : registros) {

      if (dto.isAnyNull()) {
        log.error("Campos nulos: {}", dto);
        continue;
      }

      try {
        procesarDonante(dto);
      } catch (Exception e) {
        log.error("Error procesando DTO {}",dto,e);
      }

    }
  }

  private void procesarDonante(RegistroDonanteDTO dto) {
    if (dto.esHumana()) {
      humanaRepository.save(mapper.toHumana(dto));
    } else if (dto.esJuridica()) {
      juridicaRepository.save(mapper.toJuridica(dto));
    } else {
      throw new RuntimeException("Tipo de persona inválido");
    }
  }

}
