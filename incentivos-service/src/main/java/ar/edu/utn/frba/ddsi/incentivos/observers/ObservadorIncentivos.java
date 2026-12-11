package ar.edu.utn.frba.ddsi.incentivos.observers;

/**
 * Interesados en los logros de los donantes (Observer). Hoy son dos: el aviso al donante por
 * notificaciones-service y la difusión en redes con n8n (de cada insignia y del podio del ranking mensual).
 *
 * <p>Se les avisa después de que la transacción se confirmó, para no anunciar un logro que después
 * se deshace. Cada observador maneja sus propios errores: si uno falla, el resto igual se entera.</p>
 */
public interface ObservadorIncentivos {

    default void misionCumplida(MisionCumplida datos) {
    }

    default void categoriaCambiada(CambioDeCategoria datos) {
    }

    /** Se generó (o se volvió a generar) el ranking de un mes que tiene al menos un donante. */
    default void rankingGenerado(RankingGenerado datos) {
    }
}
