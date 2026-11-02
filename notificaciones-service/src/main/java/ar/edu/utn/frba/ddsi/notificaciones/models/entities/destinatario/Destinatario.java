package ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class Destinatario {

    @Column(name = "destinatario_nombre")
    private String nombre;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "notificacion_destinatario_contacto",
        joinColumns = @JoinColumn(name = "notificacion_id")
    )
    private List<Contacto> contactos = new ArrayList<>();

    // Usuario de autenticacion-service dueño de la notificacion (null para administradores o eventos que no lo informan)
    @Column(name = "destinatario_usuario_id")
    private Long usuarioId;

    public Destinatario(String nombre) {
        this.nombre = nombre;
        this.contactos = new ArrayList<>();
    }

    public Destinatario(String nombre, List<Contacto> contactos) {
        this(nombre, contactos, null);
    }
}
