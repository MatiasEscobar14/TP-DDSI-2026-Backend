package ar.edu.utn.frba.ddsi.donaciones.models.entities;

public final class ElegibilidadPlanificacion {
    private ElegibilidadPlanificacion() {}
    public static boolean esElegible(Donacion d, MedidasLogisticas m, Long registroId) {
        var e = d.getEntidadAsignada();
        if (d.getEstado() != ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion.ASIGNACION_REALIZADA) return false;
        if (m == null || e == null || e.getUbicacion() == null || d.getBienes() == null || d.getBienes().isEmpty()) return false;
        if (d.getBienes().stream().anyMatch(b -> b == null || b.getUnidad() == null || b.getCantidad() == null || b.getCantidad() <= 0)) return false;
        var u = e.getUbicacion();
        if (coordenada(u.getLatitud(), 90) == null || coordenada(u.getLongitud(), 180) == null
                || u.getDireccion() == null || u.getDireccion().isBlank()) return false;
        var h = d.getDonanteHumano();
        var j = d.getDonanteJuridico();
        if (h == null && j == null) return false;
        return tieneContacto(h != null ? h.getContactos() : j.getContactos())
                && tieneContacto(e.getContactosRepresentantes()) && registroId != null;
    }
    private static boolean tieneContacto(java.util.List<Contacto> contactos) {
        return contactos != null && contactos.stream().anyMatch(c -> c != null && c.getTipoContacto() != null
                && c.getDetalle() != null && !c.getDetalle().isBlank());
    }
    public static Double coordenada(String valor, double limite) {
        try { double n = Double.parseDouble(valor); return Double.isFinite(n) && Math.abs(n) <= limite ? n : null; }
        catch (RuntimeException ex) { return null; }
    }
}
