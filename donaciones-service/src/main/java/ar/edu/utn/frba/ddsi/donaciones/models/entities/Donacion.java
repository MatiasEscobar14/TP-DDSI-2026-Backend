package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.observers.IObserver;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Donacion {
    private Long id;
    private List<Bien> bienes;
    private SubCategoria subCategoria;
    private String descripcion;
    private PersonaHumana donanteHumano;
    private PersonaJuridica donanteJuridico;
    private EntidadBeneficiaria entidadAsignada;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaUltimaModificacion;
    private EstadoDonacion estado;
    private List<HistorialEstadoDonacion> historialEstados = new ArrayList<>();
    private List<IObserver> observers = new ArrayList<>();

    public void asignar(EntidadBeneficiaria entidadAsignada) {
        setEntidadAsignada(entidadAsignada);
        if(this.donanteHumano != null) {
            this.observers.forEach(o-> o.serNotificadoPorAsignacion(donanteHumano, this));
        } else {
            this.observers.forEach(o-> o.serNotificadoPorAsignacion(donanteJuridico, this));
        }
        this.observers.forEach(o-> o.serNotificadoPorAsignacion(entidadAsignada, this));
    }

    public void agregarObserver(IObserver observer) {
        this.observers.add(observer);
    }
}
