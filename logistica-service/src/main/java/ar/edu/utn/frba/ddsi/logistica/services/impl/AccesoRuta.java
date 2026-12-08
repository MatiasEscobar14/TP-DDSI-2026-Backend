package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Ruta;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class AccesoRuta {
    private final IRutaRepository rutas;
    private final ICamionRepository camiones;
    public boolean puedeConsultar(String id, Authentication usuario) {
        return rutas.findById(id).map(r -> puedeConsultar(r, usuario)).orElse(false);
    }
    public boolean puedeConsultar(Ruta ruta, Authentication usuario) {
        if (rol(usuario, "ADMIN")) return true;
        if (rol(usuario, "CHOFER")) return esChofer(ruta, usuario);
        if (!(usuario.getDetails() instanceof Number id)) return false;
        return ruta.getEntregas().stream().anyMatch(e -> e.getDonacion() != null
                && ((e.getDonacion().getDonante() != null && Objects.equals(id.longValue(), e.getDonacion().getDonante().getUsuarioId()))
                || (e.getDonacion().getEntidadDestino() != null && Objects.equals(id.longValue(), e.getDonacion().getEntidadDestino().getUsuarioId()))));
    }
    public void validarInicio(String id, String responsable, Authentication usuario) {
        if (usuario == null || !rol(usuario, "CHOFER") || !Objects.equals(usuario.getName(), responsable)
                || !rutas.findById(id).map(r -> esChofer(r, usuario)).orElse(false))
            throw new AccessDeniedException("La ruta debe estar asignada al chofer autenticado");
    }
    private boolean esChofer(Ruta ruta, Authentication usuario) {
        if (ruta.getCamionAsignado() == null) return false;
        return camiones.findById(ruta.getCamionAsignado().getId())
                .map(c -> Objects.equals(c.getConductor(), usuario.getName())).orElse(false);
    }
    private boolean rol(Authentication a, String rol) {
        return a != null && a.getAuthorities().stream().anyMatch(g -> g.getAuthority().equals("ROLE_" + rol));
    }
}
