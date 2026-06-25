package ar.edu.utn.frba.ddsi.logistica.models.entites.logistica;

import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoEntrega;
import lombok.Data;

import java.util.List;
@Data
public class Entrega {

    private Long idEntrega;
    private Donacion donacion;
    private EstadoEntrega estado;
    private List<Foto> fotos;


}
