package ar.edu.utn.frba.ddsi.logistica.dtos;

import java.util.List;

public class RequestGenerarRutaDTO {
    private List<Long> idsDonaciones;
    private List<Long> idsCamiones;

    public RequestGenerarRutaDTO(List<Long> idsDonaciones, List<Long> idsCamiones) {
        this.idsDonaciones = idsDonaciones;
        this.idsCamiones = idsCamiones;
    }
    // Getters y setters necesarios para que Jackson serialice el JSON
    public List<Long> getIdsDonaciones() { return idsDonaciones; }
    public List<Long> getIdsCamiones() { return idsCamiones; }
}