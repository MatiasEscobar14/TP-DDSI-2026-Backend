package ar.edu.utn.frba.ddsi.logistica.dtos.output;

public record CamionDTO(
        String idCamion,
        String patente,
        Double capacidadVolumen,
        Double altura,
        Double capacidadCarga,
        Boolean estaEnDeposito,
        String chofer,
        String descripcionDonacion,
        Double latitud,
        Double longitud,
        String codigo,
        String conductor,
        ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoCamion estado,
        Boolean disponibleParaPlanificacion
){
    public CamionDTO(String idCamion, String patente, Double capacidadVolumen, Double altura,
            Double capacidadCarga, Boolean estaEnDeposito, String chofer, String descripcionDonacion,
            Double latitud, Double longitud) {
        this(idCamion, patente, capacidadVolumen, altura, capacidadCarga, estaEnDeposito, chofer,
                descripcionDonacion, latitud, longitud, null, chofer, null, null);
    }
}
