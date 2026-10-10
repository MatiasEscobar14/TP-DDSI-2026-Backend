package ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record DonacionFiltroDTO(
    EstadoDonacion estado,
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
    Integer limite,
    Long categoriaId,
    Long subcategoriaId,
    String texto
) {}