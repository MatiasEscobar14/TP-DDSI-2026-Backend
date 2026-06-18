package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntidadBeneficiaria {
    private Long id;
    private String razonSocial;
    private Ubicacion ubicacion;
    private List<Contacto> contactosRepresentantes = new ArrayList<>();
    private List<Necesidad> necesidades = new ArrayList<>();
    private List<Donacion> donacionesRecibidas = new ArrayList<>();
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaUltimaModificacion;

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

    public int cantidadDonacionesUltimoTrimestre(){
        LocalDateTime haceTresMeses =  LocalDateTime.now().minusMonths(3);

        return (int) this.donacionesRecibidas.stream()
                .filter(d -> d.getFechaCreacion().isAfter(haceTresMeses) || d.getFechaCreacion().equals(haceTresMeses))
                .count();
    }

    public void addNecesidad(Necesidad necesidad){
        this.necesidades.add(necesidad);
    }
}
