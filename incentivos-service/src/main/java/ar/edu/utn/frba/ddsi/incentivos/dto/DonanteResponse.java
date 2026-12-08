package ar.edu.utn.frba.ddsi.incentivos.dto;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.progresoCategoria.ProgresoCategoria;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class DonanteResponse {
    private long id;
    private ProgresoCategoria progresoCategoria;

    public String getCategoriaVigente() {
        return progresoCategoria.getNombreCategoria();
    }
}
