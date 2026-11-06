package ar.edu.utn.frba.ddsi.logistica.infrastructure;

import java.time.LocalDateTime;

public interface DonacionesServiceClient {
    void marcarListaParaEntregar(Long donacionId);
    void marcarEnTraslado(Long donacionId, String linkSeguimiento);
    void marcarEntregada(Long donacionId, String camionPatente, LocalDateTime fechaHoraEntrega);
    void marcarEntregaFallida(Long donacionId, String motivo);

    /**
     * Revisión de una entrega no recibida: la donación volvió al depósito (de ENTREGA_FALLIDA a EN_DEPOSITO, la única
     * salida del diagrama de estados). Falla si donaciones la rechaza.
     */
    void devolverAlDeposito(Long donacionId, String motivo, String usuarioResponsable);

    /**
     * Id de la entidad beneficiaria de la cuenta del token (GET /entidades-beneficiarias/mi-entidad), o null si la
     * cuenta no tiene entidad. Falla (IllegalStateException) si no se pudo contactar a donaciones.
     */
    Long entidadDelUsuario(String authorization);

    /** Id del donante de la cuenta del token (GET /donantes/mi-perfil), o null si no tiene. Igual que entidadDelUsuario. */
    Long donanteDelUsuario(String authorization);
}
