package ar.edu.utn.frba.ddsi.logistica.infrastructure;

import java.time.LocalDateTime;

public interface DonacionesServiceClient {
    void marcarListaParaEntregar(Long donacionId);
    void marcarEnTraslado(Long donacionId, String linkSeguimiento);
    void marcarEntregada(Long donacionId, String camionPatente, LocalDateTime fechaHoraEntrega);
    void marcarEntregaFallida(Long donacionId, String motivo);
}
