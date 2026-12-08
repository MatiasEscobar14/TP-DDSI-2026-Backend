package ar.edu.utn.frba.ddsi.logistica.models.entites.logistica;


import lombok.AllArgsConstructor;
import lombok.Data;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoCamion;
import java.time.LocalDate;
import java.util.Objects;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "camiones")
public class Camion {

    @Id
    private String id;

    private String codigo;
    private String patente;
    private String conductor;
    private Double capacidadVolumen; // m^3
    private Double altura; // m
    private Double capacidadCarga; //Kg
    private Boolean estaEnDeposito = true;
    private UbicacionCamion ubicacionActual;
    private EstadoCamion estado = EstadoCamion.DISPONIBLE;
    private String planificacionId;
    private String rutaAsignadaId;
    private LocalDate jornadaReservada;

    public EstadoCamion getEstado() {
        return estado == null ? EstadoCamion.DISPONIBLE : estado;
    }

    public boolean isDisponible() {
        return getEstado() == EstadoCamion.DISPONIBLE && Boolean.TRUE.equals(estaEnDeposito);
    }

    public boolean isDisponibleParaPlanificacion() {
        return isDisponible() && capacidadCarga != null && Double.isFinite(capacidadCarga) && capacidadCarga > 0
                && capacidadVolumen != null && Double.isFinite(capacidadVolumen) && capacidadVolumen > 0;
    }

    public void definirCapacidades(Double cargaKg, Double volumenM3, Double alturaM) {
        if (cargaKg == null || volumenM3 == null || alturaM == null || !Double.isFinite(cargaKg)
                || !Double.isFinite(volumenM3) || !Double.isFinite(alturaM) || cargaKg <= 0 || volumenM3 <= 0 || alturaM <= 0)
            throw new IllegalArgumentException("Las capacidades y altura deben ser positivas y finitas");
        capacidadCarga = cargaKg; capacidadVolumen = volumenM3; altura = alturaM;
    }

    public void modificar(String codigo, String patente, Double carga, Double volumen, Double altura) {
        validarSinTrabajoAsignado();
        if (codigo == null || codigo.isBlank() || patente == null || patente.isBlank())
            throw new IllegalArgumentException("Código y patente son obligatorios");
        definirCapacidades(carga, volumen, altura);
        this.codigo = codigo;
        this.patente = patente;
    }

    public void validarSinTrabajoAsignado() {
        if (!isDisponible() && !(getEstado() == EstadoCamion.FUERA_DE_SERVICIO && Boolean.TRUE.equals(estaEnDeposito)))
            throw new IllegalStateException("El camión tiene trabajo asignado o no está en depósito");
    }

    public void asignarConductor(String usuario) {
        if (usuario == null || usuario.isBlank()) throw new IllegalArgumentException("Debe indicar el nombre de usuario del chofer");
        if (getEstado() == EstadoCamion.EN_RECORRIDO) throw new IllegalStateException("No puede cambiarse el chofer durante el recorrido");
        conductor = usuario;
    }

    public void reservar(String solicitud, LocalDate jornada) {
        if (!isDisponible()) throw new IllegalStateException("El camión no está disponible");
        if (solicitud == null || solicitud.isBlank() || jornada == null)
            throw new IllegalArgumentException("La reserva requiere solicitud y jornada");
        estado = EstadoCamion.RESERVADO;
        planificacionId = solicitud;
        jornadaReservada = jornada;
    }

    public void confirmarAsignacion(String solicitud, String ruta) {
        if (getEstado() != EstadoCamion.RESERVADO || !Objects.equals(planificacionId, solicitud))
            throw new IllegalStateException("El camión no está reservado para esta solicitud");
        if (ruta == null || ruta.isBlank()) throw new IllegalArgumentException("La ruta es obligatoria");
        rutaAsignadaId = ruta;
        estado = EstadoCamion.ASIGNADO;
    }

    public void validarInicioRecorrido(String ruta) {
        if (getEstado() != EstadoCamion.ASIGNADO || !Objects.equals(rutaAsignadaId, ruta)
                || !Boolean.TRUE.equals(estaEnDeposito))
            throw new IllegalStateException("El camión debe estar en depósito y asignado a esta ruta");
    }

    public void iniciarRecorrido(String ruta) {
        validarInicioRecorrido(ruta);
        estado = EstadoCamion.EN_RECORRIDO;
        estaEnDeposito = false;
    }

    public void liberarReserva(String solicitud) {
        if (getEstado() != EstadoCamion.RESERVADO || !Objects.equals(planificacionId, solicitud))
            throw new IllegalStateException("Reserva ajena o ya asignada");
        estado = EstadoCamion.DISPONIBLE;
        planificacionId = null;
        jornadaReservada = null;
    }

    public void registrarRegresoAlDeposito() {
        if (getEstado() != EstadoCamion.EN_RECORRIDO)
            throw new IllegalStateException("El camión no está en recorrido");
        estado = EstadoCamion.DISPONIBLE;
        estaEnDeposito = true;
        planificacionId = null;
        rutaAsignadaId = null;
        jornadaReservada = null;
    }

    public void ponerFueraDeServicio() {
        if (!isDisponible()) throw new IllegalStateException("El camión tiene trabajo o no está en depósito");
        estado = EstadoCamion.FUERA_DE_SERVICIO;
    }

    public void habilitar() {
        if (getEstado() != EstadoCamion.FUERA_DE_SERVICIO || !Boolean.TRUE.equals(estaEnDeposito))
            throw new IllegalStateException("El camión no puede habilitarse");
        estado = EstadoCamion.DISPONIBLE;
    }

}
