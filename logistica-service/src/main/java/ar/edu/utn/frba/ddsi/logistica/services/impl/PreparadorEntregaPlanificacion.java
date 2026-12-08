package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.DonacionPlanificacionDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.DeliveryDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.*;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Bien;
import ar.edu.utn.frba.ddsi.logistica.models.enums.*;
import org.springframework.stereotype.Component;

@Component
public class PreparadorEntregaPlanificacion {
    public DeliveryDTO mapearADeliveryDTO(DonacionPlanificacionDTO d, String entregaId) {
        if (d.id() == null || !"ASIGNACION_REALIZADA".equals(d.estado())
                || d.entidadAsignada() == null || d.bienes() == null || d.bienes().isEmpty()) {
            throw new IllegalArgumentException("Donación sin asignación, destino o bienes válidos");
        }
        var destino = d.entidadAsignada();
        if (destino.latitud() == null || !Double.isFinite(destino.latitud()) || Math.abs(destino.latitud()) > 90
                || destino.longitud() == null || !Double.isFinite(destino.longitud()) || Math.abs(destino.longitud()) > 180
                || destino.direccion() == null || destino.direccion().isBlank()) {
            throw new IllegalArgumentException("El destino requiere coordenadas válidas y dirección");
        }
        boolean medido = d.pesoTotalKg() != null || d.volumenTotalM3() != null;
        double peso = 0, volumen = 0;
        for (var bien : d.bienes()) {
            if (bien == null || bien.cantidad() == null || bien.cantidad() <= 0 || bien.unidad() == null) {
                throw new IllegalArgumentException("Bien sin cantidad o unidad válida");
            }
            if (medido) { Unidad.valueOf(bien.unidad()); continue; }
            // Donaciones: informar volumenTotalM3 y pesoTotalKg para bienes en UNIDAD.
            double pesoBien = switch (Unidad.valueOf(bien.unidad())) {
                case KILOGRAMO -> bien.cantidad().doubleValue();
                case GRAMO -> bien.cantidad() / 1000.0;
                case UNIDAD -> positivo(bien.pesoTotalKg(), "pesoTotalKg");
            };
            peso += pesoBien;
            volumen += positivo(bien.volumenTotalM3(), "volumenTotalM3");
        }
        if (medido) {
            peso = positivo(d.pesoTotalKg(), "pesoTotalKg");
            volumen = positivo(d.volumenTotalM3(), "volumenTotalM3");
        }
        if (!Double.isFinite(peso) || !Double.isFinite(volumen) || peso < 0.01 || volumen < 0.01) {
            throw new IllegalArgumentException("El peso y volumen totales deben ser al menos 0.01");
        }
        return new DeliveryDTO(entregaId, destino.latitud(), destino.longitud(), destino.direccion(), peso, volumen);
    }

    private double positivo(Double valor, String campo) {
        if (valor == null || !Double.isFinite(valor) || valor <= 0) {
            throw new IllegalArgumentException("Falta " + campo + " positivo");
        }
        return valor;
    }

    public Donacion mapearADonacion(DonacionPlanificacionDTO dto) {
        var donacion = new Donacion();
        donacion.setIdDonacion(dto.id());
        donacion.setRegistroDonacionId(dto.registroDonacionId());
        donacion.setEstado(EstadoDonacion.ASIGNACION_REALIZADA);
        var donante = new Donante();
        donante.setNombre(dto.nombreDonante());
        donante.setIdDonante(dto.donanteId());
        donante.setUsuarioId(dto.donanteUsuarioId());
        donante.setContactos(contactos(dto.contactosDonante()));
        donacion.setDonante(donante);
        var entidad = new EntidadBeneficiaria();
        entidad.setIdEntidad(dto.entidadAsignada().id());
        entidad.setUsuarioId(dto.entidadAsignada().usuarioId());
        entidad.setContacto(contactos(dto.entidadAsignada().contactos()));
        entidad.setRazonSocial(dto.entidadAsignada().razonSocial());
        var ubicacion = new Ubicacion();
        ubicacion.setDireccion(dto.entidadAsignada().direccion());
        ubicacion.setLatitud(dto.entidadAsignada().latitud().toString());
        ubicacion.setLongitud(dto.entidadAsignada().longitud().toString());
        entidad.setUbicacion(ubicacion);
        donacion.setEntidadDestino(entidad);
        donacion.setBienes(dto.bienes().stream().map(b -> {
            Bien bien = new Bien();
            bien.setDescripcion(b.descripcion());
            bien.setCantidad(b.cantidad());
            bien.setUnidad(Unidad.valueOf(b.unidad()));
            return bien;
        }).toList());
        return donacion;
    }
    private java.util.List<Contacto> contactos(java.util.List<ar.edu.utn.frba.ddsi.logistica.events.dto.ContactoDTO> origen) {
        if (origen == null) return java.util.List.of();
        return origen.stream().map(c -> {
            Contacto contacto = new Contacto();
            contacto.setTipoContacto(TipoContacto.valueOf(c.medio().toUpperCase(java.util.Locale.ROOT)));
            contacto.setDetalle(c.contacto());
            contacto.setPredeterminado(c.predeterminado());
            return contacto;
        }).toList();
    }
}
