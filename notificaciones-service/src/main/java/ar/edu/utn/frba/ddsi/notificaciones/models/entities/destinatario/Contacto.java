package ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class Contacto {
    @Column(name = "medio")
    private String medio;

    @Column(name = "contacto")
    private String contacto;

    @Column(name = "predeterminado")
    private Boolean predeterminado;
}

