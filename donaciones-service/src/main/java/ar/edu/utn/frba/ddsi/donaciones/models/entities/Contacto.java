package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoContacto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class Contacto {
    @Column(name = "detalle", nullable = false)
    private String detalle;
    @Enumerated(EnumType.STRING)
    private TipoContacto tipoContacto;
    @Column(name = "es_predeterminado", nullable = false)
    private Boolean esPredeterminado;

    public Contacto(String detalle, TipoContacto tipoContacto){
        this.tipoContacto = tipoContacto;
        this.esPredeterminado = tipoContacto == TipoContacto.CORREO;
        if (tipoContacto == TipoContacto.WHATSAPP || tipoContacto == TipoContacto.SMS){
            String telefonoNormalizado = detalle.trim().replaceAll("[\\s-]", "");
            if(!telefonoNormalizado.matches("^[+]?[0-9]{8,15}$")){
                throw new IllegalArgumentException("El formato de Telefono/Wpp es inválido:" + detalle);
            }
            this.detalle = telefonoNormalizado;
        } else if (tipoContacto == TipoContacto.CORREO){
            String correoNormalizado = detalle.trim();
            if(!correoNormalizado.matches("(?U)^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")){
                throw new IllegalArgumentException("El formato del correo electrónico no es válido: " + detalle);
            }
            this.detalle = correoNormalizado;
        } else {
            this.detalle = detalle.trim();
        }
    }
}
