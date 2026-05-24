package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
public class EntidadBeneficiaria {
    private String razonSocial;
    private Ubicacion ubicacion;
    private List<Contacto> contactosRepresentantes;
    private List<Necesidad> necesidades;
    private List<Donacion> donacionesRecibidas;

    public List<Necesidad> getNecesidadesCompletadas(){
        return necesidades.stream()
                .filter(Necesidad::getCompletada)
                .toList();
    }

    public List<Necesidad> getNecesidadesPendientes(){
        return necesidades.stream()
                .filter(necesidad -> !necesidad.getCompletada())
                .toList();
    }

    public boolean leSirveSubCategoria(SubCategoria subCategoriaDonacion){
        return this.getNecesidadesPendientes().stream()
                .anyMatch(necesidad -> necesidad.getSubCategoria().equals(subCategoriaDonacion));
    }
    public int cantidadDonacionesUltimoTrimestre(){
        LocalDate haceTresMeses = LocalDate.now().minusMonths(3);
        //TODO
        return (int) this.donacionesRecibidas.stream()
                .filter(d -> d.getFecha().isAfter(haceTresMeses)|| d.getFecha().equals(haceTresMeses))
                .count();
    }
}
