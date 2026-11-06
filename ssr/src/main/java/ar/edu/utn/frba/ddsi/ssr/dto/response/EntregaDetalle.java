package ar.edu.utn.frba.ddsi.ssr.dto.response;

import ar.edu.utn.frba.ddsi.ssr.dto.enums.EstadoEntrega;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Una entrega (GET /entregas/{id} de logistica-service), para que la entidad confirme la recepción (P22). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record EntregaDetalle(
        String id,
        Donacion donacion,
        Long entidadBeneficiariaId,
        String direccionDestino,
        String patenteCamion,
        EstadoEntrega estado,
        LocalDateTime fechaEntrega,
        List<Foto> fotosRecepcion,
        String justificacionFallo
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Donacion(Long donacionId, String subcategoria, double cantidad) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Foto(String rutaArchivo, String nombre) {}

    public String subcategoria() {
        return donacion == null || donacion.subcategoria() == null ? "Donación" : donacion.subcategoria();
    }

    public String cantidadTexto() {
        return donacion == null ? "—"
                : BigDecimal.valueOf(donacion.cantidad()).stripTrailingZeros().toPlainString().replace('.', ',');
    }

    /** Solo en traslado se puede confirmar o informar que no llegó. */
    public boolean enTraslado() {
        return estado == EstadoEntrega.EN_TRASLADO;
    }

    public List<Foto> fotos() {
        return fotosRecepcion == null ? List.of() : fotosRecepcion;
    }
}
