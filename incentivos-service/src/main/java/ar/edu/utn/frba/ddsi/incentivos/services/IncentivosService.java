package ar.edu.utn.frba.ddsi.incentivos.services;

import ar.edu.utn.frba.ddsi.incentivos.dto.DonacionRequest;
import ar.edu.utn.frba.ddsi.incentivos.dto.InsigniasResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.MetricasResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.MisionesResponse;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.repositories.categorias.ICategoriasRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.donaciones.IDonacionesRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.donante.IDonanteRepository;
import org.springframework.stereotype.Service;

@Service
public class IncentivosService implements IIncentivosService {
    private IDonanteRepository donanteRepository;
    private IDonacionesRepository donacionesRepository;
    private ICategoriasRepository categoriasRepository;

    public IncentivosService(IDonanteRepository donanteRepository,
                             IDonacionesRepository donacionesRepository,
                             ICategoriasRepository categoriasRepository) {
        this.donanteRepository = donanteRepository;
        this.donacionesRepository = donacionesRepository;
        this.categoriasRepository = categoriasRepository;
    }

    @Override
    public MetricasResponse obtenerMetricas(long id) {
        return null;
    }

    @Override
    public MisionesResponse obtenerMisiones(long id) {
        return null;
    }

    @Override
    public InsigniasResponse obtenerInsignias(long id) {
        return null;
    }

    @Override
    public void registrarDonacion(DonacionRequest donacionRequest) {

    }

    private Donacion mapToDonacion(DonacionRequest donacionRequest) {
        return null; //TODO
    }
}
