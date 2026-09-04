package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import ar.edu.utn.frba.ddsi.common.Persona;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoContacto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="contacto")
public class Contacto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "persona_id", referencedColumnName = "id")
    private Persona persona;
    @Column(name = "detalle", nullable = false)
    private String detalle;
    @Enumerated(EnumType.STRING)
    private TipoContacto tipoContacto;
    @Column(name = "es_predeterminado", nullable = false)
    private Boolean esPredeterminado;

    public Contacto(String detalle, TipoContacto tipoContacto){
        this.detalle = detalle.trim();
        this.tipoContacto = tipoContacto;
        // ver excepciones mas adelante
        //TODO
        if (tipoContacto == TipoContacto.WHATSAPP || tipoContacto == TipoContacto.SMS){
            if(!detalle.matches("^[+]?[0-9]{8,15}$")){
                throw new IllegalArgumentException("El formato de Telefono/Wpp es inválido:" + detalle);
            }
        }
        if (tipoContacto == TipoContacto.CORREO){
           if(!detalle.matches("^[\\w.-]+@[\\w.-]+\\.[a-z]{2,}$")){
               throw new IllegalArgumentException("El formato del correo electrónico no es válido: " + detalle);
           }
        }

    }
}
