package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.RegistroDonanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.mappers.DonanteMapper;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IDonanteService;
import ar.edu.utn.frba.ddsi.donaciones.utils.interfaces.IDataReader;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.io.InputStream;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DonanteService implements IDonanteService {

  private final IDataReader dataReader;
  private final DonanteMapper mapper;
/*  private final HumanaRepository humanaRepository;
  private final JuridicaRepository juridicaRepository;*/

  @Override
  public void importarDonantes(InputStream inputStream) {

    List<RegistroDonanteDTO> registros = dataReader.leerDatos(inputStream);

/*    for (RegistroDonanteDTO dto : registros) {
      try {
        validar(dto);

        if (esHumana(dto)) {
          humanaRepository.guardar(mapper.toHumana(dto));
        } else if (esJuridica(dto)) {
          juridicaRepository.guardar(mapper.toJuridica(dto));
        }

      } catch (Exception e) {
        System.out.println("Error procesando: " + dto + " | " + e.getMessage());
      }
    }*/
  }
}
