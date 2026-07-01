package ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones;

import lombok.Data;

import java.util.List;
@Data
public class Donante {
    private Long idDonante;
    private String nombre;
    private List<Contacto> contactos;

}
