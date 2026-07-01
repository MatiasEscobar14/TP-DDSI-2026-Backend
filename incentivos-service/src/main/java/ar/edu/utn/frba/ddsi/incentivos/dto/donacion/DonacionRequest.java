package ar.edu.utn.frba.ddsi.incentivos.dto.donacion;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class DonacionRequest {
    private Long donacionId;
    private Long donanteId;
    private LocalDate fechaDeDonacion;
    private Integer cantidadDeBienes;
    private List<CategoriaDTO> categorias;
    private Boolean entregadaExitosamente;
}
