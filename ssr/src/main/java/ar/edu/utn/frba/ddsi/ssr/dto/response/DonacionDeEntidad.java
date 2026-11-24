package ar.edu.utn.frba.ddsi.ssr.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Una donación asignada a la entidad, con el estado en que está su entrega (pantalla P21). Se arma con lo que sabe
 * logística: las asignadas que todavía no tienen ruta y las entregas (planificadas, en traslado, entregadas o no
 * recibidas). Una donación que no se recibió y se volvió a enviar aparece una vez por cada entrega.
 */
public record DonacionDeEntidad(
        Long donacionId,
        String entregaId,
        String subcategoria,
        double cantidad,
        Estado estado,
        String patenteCamion,
        LocalDateTime fechaEntrega,
        String motivo
) {

    /** Estado visto por la entidad, en el orden en que avanza una donación. */
    public enum Estado {
        ASIGNADA("Asignación realizada", "Espera un camión para salir del depósito"),
        LISTA_PARA_ENTREGAR("Lista para entregar", "Ya tiene camión y ruta"),
        EN_TRASLADO("En traslado", "El camión está en camino"),
        ENTREGADA("Entregada", "Recibida por la entidad"),
        NO_RECIBIDA("No recibida", "La entrega no se concretó");

        private final String etiqueta;
        private final String detalle;

        Estado(String etiqueta, String detalle) {
            this.etiqueta = etiqueta;
            this.detalle = detalle;
        }

        public String getEtiqueta() {
            return etiqueta;
        }

        public String getDetalle() {
            return detalle;
        }
    }

    public String cantidadTexto() {
        return BigDecimal.valueOf(cantidad).stripTrailingZeros().toPlainString().replace('.', ',');
    }
}
