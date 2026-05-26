package ar.edu.utn.frba.ddsi.incentivos.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;

import java.time.LocalDate;
import java.util.List;

@Getter
@AllArgsConstructor
public class DonacionRequest {
    @NonNull
    private Long donacionId;
    @NonNull
    private Long donanteId;
    @NonNull
    private LocalDate fechaDeDonacion;
    @NonNull
    private Integer cantidadDeBienes;
    @NonNull
    private List<Long> categorias;
    @NonNull
    private Boolean entregadaExitosamente;
}
