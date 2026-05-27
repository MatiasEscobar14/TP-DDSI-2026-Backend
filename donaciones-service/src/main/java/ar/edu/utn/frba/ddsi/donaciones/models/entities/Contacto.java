package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoContacto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class Contacto {
    private String detalle;
    private TipoContacto tipoContacto;
    private Boolean esPredeterminado;

    public Contacto(String detalle, TipoContacto tipoContacto){
        this.detalle = detalle.trim();
        this.tipoContacto = tipoContacto;
        // ver excepciones mas adelante
        //TODO
        if (tipoContacto == TipoContacto.WHATSAPP || tipoContacto == TipoContacto.TELEFONO){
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
