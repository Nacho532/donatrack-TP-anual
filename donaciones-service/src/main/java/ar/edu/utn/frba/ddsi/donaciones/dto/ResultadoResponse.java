package ar.edu.utn.frba.ddsi.donaciones.dto;

public record ResultadoResponse (
        Long necesidadId,
        Long entidadId,
        String razonSocial,
        String descripcionNecesidad,
        java.math.BigDecimal cantidadRequerida,
        String tipoUrgencia
){

}
