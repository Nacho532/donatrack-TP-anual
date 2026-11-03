package ar.edu.utn.frba.ddsi.ssr.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Donación pendiente de entrega que necesita revisión (GET /donaciones?requiereRevisionManual=true de logística).
 *
 * @param entregaNoRecibida true si la entidad informó que no la recibió; false si el planificador no pudo asignarla
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DonacionEnRevision(
        Long donacionId,
        Long entidadBeneficiariaId,
        String direccionDestino,
        String subcategoria,
        double cantidad,
        int intentosFallidos,
        String ultimoMotivoFallo,
        boolean entregaNoRecibida
) {

    /** "24", "2,5": sin decimales de más. */
    public String cantidadTexto() {
        return java.math.BigDecimal.valueOf(cantidad).stripTrailingZeros().toPlainString().replace('.', ',');
    }
}
