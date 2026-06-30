package ar.edu.utn.frba.ddsi.donaciones.events.dto;

import ar.edu.utn.frba.ddsi.donaciones.dto.output.CategoriaDTO;

import java.time.LocalDate;
import java.util.List;

public record DonacionRegistradaDTO(
        Long donacionId,
        Long donanteId,
        LocalDate fechaDeDonacion,
        Integer cantidadDeBienes,
        List<CategoriaDTO> categorias,
        Boolean entregadaExitosamente
) {}
