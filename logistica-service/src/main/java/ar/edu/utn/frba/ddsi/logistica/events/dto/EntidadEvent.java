package ar.edu.utn.frba.ddsi.logistica.events.dto;

import ar.edu.utn.frba.ddsi.logistica.events.dto.ContactoDTO;

import java.util.List;

public record EntidadEvent(String razonSocial, List<ContactoDTO> contactos) {
}
