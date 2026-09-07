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
import jakarta.persistence.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "entidad_beneficiaria")
public class EntidadBeneficiaria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "nombre", nullable = false)
    private String razonSocial;
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "ubicacion_id", referencedColumnName = "id")
    private Ubicacion ubicacion;
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "entidad_contactos", joinColumns = @JoinColumn(name = "entidad_beneficiaria_id"))
    private List<Contacto> contactosRepresentantes = new ArrayList<>();
    @OneToMany(mappedBy = "entidadBeneficiaria")
    private List<Necesidad> necesidades = new ArrayList<>();
    @OneToMany(mappedBy = "entidadAsignada")
    private List<Donacion> donacionesRecibidas = new ArrayList<>();
    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;
    @Column(name = "ultima_fecha_modificacion", nullable = false)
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
